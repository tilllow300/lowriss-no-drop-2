# Lowriss No Drop

Fabric-Mod für Minecraft 1.21.11 (nur Client). Geschützte Items (Elytra, Mace, Netherite-Rüstung, ...)
lassen sich nicht droppen. Schloss-Symbol im Inventar, Menü mit Designs (Standardtaste: K).

## JAR bauen (GitHub)
1. Neues Repository auf GitHub erstellen und alle Dateien dieses Ordners hochladen.
2. Reiter **Actions** -> Workflow **build** läuft automatisch (oder "Run workflow").
3. Fertig gebaut: im Lauf unter **Artifacts** -> `lowest-no-drop` -> JAR (nicht die `-sources.jar`).
4. JAR in den `mods`-Ordner legen (Fabric Loader + Fabric API nötig).
