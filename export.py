from os import system, chdir, path
from json import loads, dump

TOML_FILE = "beatback.bundles.toml"
FM_CONFIG_FILE = "config/fancymenu/options.txt"
PAKKU_FILE = "pakku.json"
VERSION_FILE = "version.txt"

chdir(path.dirname(path.abspath(__file__)) + "/dev/corebundle")
system("./build.sh")
ver = [i for i in open(f"src/main/resources/{TOML_FILE}").readlines() if i.replace(" ", "").startswith("version=")][0].replace(" ", "").replace('"', "").removeprefix("version=").removesuffix("\n")

chdir(path.dirname(path.abspath(__file__)))
with open(VERSION_FILE, "w+") as f: f.write(ver)

# ogpakku = open(PAKKU_FILE).read()
# pakku = loads(ogpakku)
# pakku["version"] = ver
# with open(PAKKU_FILE, "w+") as f: dump(pakku, f)

# ogoptions = open(FM_CONFIG_FILE).read()
# changedoptions = ogoptions.replace("B:modpack_mode = 'false';", "B:modpack_mode = 'true';").replace("B:show_customization_overlay = 'true';", "B:show_customization_overlay = 'false';")
# with open(FM_CONFIG_FILE, "w+") as f: f.write(changedoptions)

# system("java -jar pakku.jar export")
# with open(PAKKU_FILE, "w+") as f: f.write(ogpakku)
# with open(FM_CONFIG_FILE, "w+") as f: f.write(ogoptions)