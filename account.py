"""Вход через Microsoft: браузер открывает страницу Microsoft, код возвращается на localhost.

Пароль в лаунчер не попадает. На диске хранится только токен обновления,
на Windows он зашифрован средствами системы (DPAPI) для текущего пользователя.
"""
import inspect
import os
import sys
import time
import webbrowser
from http.server import BaseHTTPRequestHandler, HTTPServer

from minecraft_launcher_lib import microsoft_account as ms


def _crypt(data, protect):
    if os.name != "nt":
        return data
    import ctypes
    from ctypes import wintypes

    class Blob(ctypes.Structure):
        _fields_ = [("size", wintypes.DWORD), ("data", ctypes.POINTER(ctypes.c_char))]

    source = Blob(len(data), ctypes.cast(ctypes.create_string_buffer(data, len(data)), ctypes.POINTER(ctypes.c_char)))
    result = Blob()
    function = ctypes.windll.crypt32.CryptProtectData if protect else ctypes.windll.crypt32.CryptUnprotectData
    if not function(ctypes.byref(source), None, None, None, None, 0, ctypes.byref(result)):
        raise OSError("не удалось обработать сохранённый вход")
    try:
        return ctypes.string_at(result.data, result.size)
    finally:
        ctypes.windll.kernel32.LocalFree(result.data)


def call(function, **values):
    """В разных версиях библиотеки есть или нет параметр client_secret и redirect_uri."""
    names = inspect.signature(function).parameters
    if "client_secret" in names:
        values["client_secret"] = None
    return function(**{key: value for key, value in values.items() if key in names})


def client_id():
    folder = getattr(sys, "_MEIPASS", os.path.dirname(os.path.abspath(__file__)))
    try:
        with open(os.path.join(folder, "client_id.txt"), encoding="utf-8") as file:
            return file.read().strip()
    except OSError:
        return ""


class Store:
    def __init__(self, folder):
        self.path = os.path.join(folder, "account.bin")

    def load(self):
        try:
            with open(self.path, "rb") as file:
                return _crypt(file.read(), False).decode("utf-8").split("\n", 1)  # имя, токен
        except (OSError, ValueError):
            return None

    def save(self, name, refresh_token):
        os.makedirs(os.path.dirname(self.path), exist_ok=True)
        with open(self.path, "wb") as file:
            file.write(_crypt(f"{name}\n{refresh_token}".encode("utf-8"), True))

    def clear(self):
        if os.path.exists(self.path):
            os.remove(self.path)


def login(app_id, timeout=300):
    """Открывает браузер и ждёт ответа Microsoft. Возвращает профиль игрока."""
    answer = []

    class Handler(BaseHTTPRequestHandler):
        def do_GET(self):
            if "code=" in self.path or "error=" in self.path:
                answer.append(self.path)
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.end_headers()
            self.wfile.write("<h2>Готово. Вернитесь в Prizma Launcher.</h2>".encode("utf-8"))

        def log_message(self, *args):
            pass

    with HTTPServer(("127.0.0.1", 0), Handler) as server:
        redirect = f"http://localhost:{server.server_port}"
        url, state, verifier = ms.get_secure_login_data(app_id, redirect)
        server.timeout = 1
        webbrowser.open(url)
        deadline = time.time() + timeout
        while not answer and time.time() < deadline:
            server.handle_request()
    if not answer:
        raise TimeoutError("вход не завершён в браузере")
    if "error=" in answer[0]:
        raise PermissionError("вход отменён")
    code = ms.parse_auth_code_url(redirect + answer[0], state)
    return call(ms.complete_login, client_id=app_id, redirect_uri=redirect, auth_code=code, code_verifier=verifier)


def refresh(app_id, token):
    return call(ms.complete_refresh, client_id=app_id, redirect_uri="http://localhost", refresh_token=token)


def explain(error):
    known = {"AzureAppNotPermitted": "Microsoft ещё не одобрила этот лаунчер",
             "AccountNotOwnMinecraft": "на этом аккаунте не куплен Minecraft",
             "InvalidRefreshToken": "вход устарел, войдите снова"}
    return known.get(type(error).__name__, str(error) or type(error).__name__)
