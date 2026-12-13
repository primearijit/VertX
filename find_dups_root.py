import xml.etree.ElementTree as ET
import glob

print("Checking app/src/main/res/values/")
resources = {}
for f in glob.glob('app/src/main/res/values/*.xml'):
    tree = ET.parse(f)
    for elem in tree.getroot():
        name = elem.get('name')
        if name:
            key = (elem.tag, name)
            if key in resources:
                print(f"DUPLICATE in values/: {key} in {resources[key]} and {f}")
            else:
                resources[key] = f

print("Checking app/src/main/res/values-es/")
resources_es = {}
for f in glob.glob('app/src/main/res/values-es/*.xml'):
    tree = ET.parse(f)
    for elem in tree.getroot():
        name = elem.get('name')
        if name:
            key = (elem.tag, name)
            if key in resources_es:
                print(f"DUPLICATE in values-es/: {key} in {resources_es[key]} and {f}")
            else:
                resources_es[key] = f
