"""Проверка на сборочном сервере: список версий, установка и команда запуска."""
import main

versions = main.Api().versions()
assert versions and versions[-1] == main.OLDEST, versions[-3:]
version = "1.21.1"
main.mll.install.install_minecraft_version(version, main.GAME_DIR)
command = main.demo_command(version)
assert "--demo" in command, "нет демо-режима"
print("ok:", len(versions), "версий, команда из", len(command), "частей")
