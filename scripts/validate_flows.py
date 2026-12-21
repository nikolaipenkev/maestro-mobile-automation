"""Check repository-specific conventions before running Maestro on a device."""
from pathlib import Path
import xml.etree.ElementTree as ET
import yaml

root = Path(__file__).resolve().parents[1]
suite = root / ".maestro"
app_id = "dev.portfolio.pocketledger"
ids = {i.attrib['name'] for i in ET.parse(root / "app/src/main/res/values/ids.xml").getroot()}
files = sorted(suite.rglob("*.yaml"))
assert files, "No flows found"
for path in files:
    config, commands = list(yaml.safe_load_all(path.read_text()))
    assert config["appId"] == app_id, path
    assert isinstance(commands, list) and commands, path
    if path.parent.name == "flows":
        assert config.get("name") and config.get("tags"), path
        assert commands[0] == {"runFlow": "../shared/reset.yaml"}, path
    for cmd in commands:
        if not isinstance(cmd, dict):
            continue
        if "runFlow" in cmd:
            target = (path.parent / cmd["runFlow"]).resolve()
            assert target.is_relative_to(suite) and target.is_file(), (path, target)
        for arg in cmd.values():
            if isinstance(arg, dict) and "id" in arg:
                assert arg["id"].startswith(app_id + ":id/"), (path, arg)
                assert arg["id"].split("/")[-1] in ids, (path, arg)
print(f"Validated {len(files)} flow files and resource IDs.")
