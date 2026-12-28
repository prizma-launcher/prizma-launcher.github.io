"""Prizma Launcher для Windows: окно на HTML + установка и запуск через minecraft-launcher-lib.

Пока без входа в аккаунт Microsoft, поэтому игра запускается в официальном демо-режиме.
"""
import base64
import os
import subprocess
import sys
import threading
import uuid

import minecraft_launcher_lib as mll

GAME_DIR = os.path.join(os.getenv("APPDATA") or os.path.expanduser("~"), ".prizma")
OLDEST = "1.13"  # в более старых версиях демо-режим не гарантирован


def resource(name):
    return os.path.join(getattr(sys, "_MEIPASS", os.path.dirname(os.path.abspath(__file__))), name)


def demo_command(version):
    options = {"username": "Player", "uuid": uuid.uuid4().hex, "token": "0",
               "demo": True, "launcherName": "Prizma"}
    return mll.command.get_minecraft_command(version, GAME_DIR, options)


class Api:
    """Методы без подчёркивания вызываются из ui.html."""

    def __init__(self):
        self._state = {"text": "Выберите версию и нажмите «Играть»", "value": 0, "max": 0, "busy": False}
        self._lock = threading.Lock()

    def versions(self):
        result = []
        for item in mll.utils.get_version_list():  # от новых к старым
            if item["type"] == "release":
                result.append(item["id"])
                if item["id"] == OLDEST:
                    break
        return result

    def installed(self):
        return [item["id"] for item in mll.utils.get_installed_versions(GAME_DIR)]

    def status(self):
        return dict(self._state)

    def play(self, version):
        with self._lock:
            if self._state["busy"]:
                return
            self._state.update(busy=True, value=0, max=0, text="Готовлю файлы…")
        threading.Thread(target=self._run, args=(version,), daemon=True).start()

    def _run(self, version):
        try:
            os.makedirs(GAME_DIR, exist_ok=True)
            mll.install.install_minecraft_version(version, GAME_DIR, callback={
                "setStatus": lambda text: self._state.update(text=text),
                "setProgress": lambda value: self._state.update(value=value),
                "setMax": lambda value: self._state.update(max=value),
            })
            self._state.update(text="Игра запущена (демо-режим)", value=1, max=1)
            game = subprocess.Popen(demo_command(version), cwd=GAME_DIR,
                                    creationflags=getattr(subprocess, "CREATE_NO_WINDOW", 0))
            code = game.wait()
            self._state["text"] = "Игра закрыта" if code == 0 else f"Игра завершилась с ошибкой {code}"
        except Exception as error:  # показываем причину в окне, а не падаем молча
            self._state["text"] = f"Ошибка: {error}"
        finally:
            self._state["busy"] = False

    def open_folder(self):
        os.makedirs(GAME_DIR, exist_ok=True)
        os.startfile(GAME_DIR)  # только Windows

    def save_skin(self, index, data_url):
        folder = os.path.join(os.path.expanduser("~"), "Downloads")
        os.makedirs(folder, exist_ok=True)
        path = os.path.join(folder, f"prizma-skin-{int(index) + 1}.png")
        with open(path, "wb") as file:
            file.write(base64.b64decode(data_url.split(",", 1)[1]))
        return path


def main():
    import webview

    webview.create_window("Prizma Launcher (неофициальный)", resource("ui.html"), js_api=Api(),
                          width=1240, height=760, min_size=(1100, 700), background_color="#151214")
    webview.start(private_mode=False)  # иначе монеты и скины не сохраняются


if __name__ == "__main__":
    main()
