# ===== Configuration =====
JAVAC = javac
JAVA  = java

SRC_MAIN = src/main/java
SRC_TEST = test
BIN = bin

# Trouver tous les fichiers .java
SOURCES = $(shell find $(SRC_MAIN) $(SRC_TEST) -name "*.java")

MAIN_CLASS = test.MainTest

# ===== Règles =====

all: compile

compile:
	@echo "📦 Compilation du projet..."
	@mkdir -p $(BIN)
	$(JAVAC) -d $(BIN) $(SOURCES)

run: compile
	@echo "⏱️ Exécution..."
	$(JAVA) -cp $(BIN) $(MAIN_CLASS)

clean:
	@echo "🧹 Nettoyage..."
	rm -rf $(BIN)

rebuild: clean compile

.PHONY: all compile run clean rebuild
