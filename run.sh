#!/bin/bash

# Configuration
SRC_DIR="src"               # Dossier où sont stockés tes fichiers .java
BIN_DIR="bin"               # Dossier pour les fichiers compilés
MAIN_CLASS="projet_gi.NetEx02"

# Création du dossier bin s'il n'existe pas
mkdir -p "$BIN_DIR"

# Compilation des fichiers Java
echo "Compilation en cours..."
javac -d "$BIN_DIR" -cp "lib/*" $(find $SRC_DIR -name "*.java")
if [ $? -ne 0 ]; then
    echo "Erreur de compilation"
    exit 1
fi

# Exécution du programme
echo "Exécution du programme..."
java -cp "$BIN_DIR:lib/*" "$MAIN_CLASS"
