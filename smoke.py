"""Проверка на сборочном сервере: список версий, установка и команда запуска."""
import main

versions = main.Api().versions()
assert versions and versions[-1] == main.OLDEST, versions[-3:]
version = "1.21.1"
main.mll.install.install_minecraft_version(version, main.GAME_DIR)
command = main.game_command(version)
assert "--demo" in command, "нет демо-режима"
full = main.game_command(version, {"name": "Test", "id": "0" * 32, "access_token": "x"})
assert "--demo" not in full, "у вошедшего игрока не должно быть демо"

# подписи функций входа совпадают с установленной библиотекой
import inspect
import account
ms = account.ms
url, state, verifier = ms.get_secure_login_data("00000000-0000-0000-0000-000000000000", "http://localhost:1")
assert url.startswith("https://") and state and verifier
for function, values in ((ms.complete_login, {"client_id", "redirect_uri", "auth_code", "code_verifier"}),
                         (ms.complete_refresh, {"client_id", "redirect_uri", "refresh_token"})):
    names = inspect.signature(function).parameters
    required = {n for n, p in names.items() if p.default is p.empty}
    assert required <= values | {"client_secret"}, (function.__name__, required)
store = account.Store(main.GAME_DIR + "-test")
store.save("Тест", "token")
assert store.load() == ["Тест", "token"]
store.clear()
print("ok:", len(versions), "версий, команда из", len(command), "частей")
