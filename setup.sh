#!/bin/sh
# Pakai: sh setup.sh namaanda   (huruf kecil/angka, diawali huruf)
set -e
echo "$1" | grep -Eq '^[a-z][a-z0-9]*$' || { echo "Username tidak valid"; exit 1; }
find src -name "*.java" -exec sed -i.bak "s/usernamespringbootplantcare/${1}springbootplantcare/g" {} +
sed -i.bak "s/username-proyek/${1}-proyek/g" pom.xml sonar-project.properties
find . -name '*.bak' -delete
mv src/main/java/org/delcom/usernamespringbootplantcare "src/main/java/org/delcom/${1}springbootplantcare"
