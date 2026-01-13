# =====================================================
#                CONFIGURATION GÉNÉRALE
# =====================================================

JAVAC = javac
JAVA  = java

SRC_MAIN = src/main/java
SRC_TEST = test
BIN = bin

# =====================================================
#           DÉTECTION DES SOURCES JAVA
# =====================================================

SOURCES = $(shell find $(SRC_MAIN) $(SRC_TEST) -name "*.java")

# =====================================================
#               CLASSES MAIN
# =====================================================

# Structures de recherche numériques (int)
MAIN_NUMERIC = test.MainTest

# Structures lexicales (Trie, Patricia string, Briandais)
MAIN_TRIE = test.MainTrieTest

# Patricia Trie binaire (structure spéciale, test dédié)
MAIN_PATRICIA_BINARY = test.MainPatriciaBinaryTest

# =====================================================
#                    RÈGLES
# =====================================================

all: compile

compile:
	@echo "📦 Compilation du projet..."
	@mkdir -p $(BIN)
	$(JAVAC) -d $(BIN) $(SOURCES)

# =====================================================
#               EXÉCUTIONS
# =====================================================

run-numeric: compile
	@echo "⏱️ Exécution — Structures numériques"
	$(JAVA) -cp $(BIN) $(MAIN_NUMERIC)

run-trie: compile
	@echo "🔤 Exécution — Structures lexicales"
	$(JAVA) -cp $(BIN) $(MAIN_TRIE)

run-patricia-binary: compile
	@echo "🧬 Exécution — Patricia Trie binaire"
	$(JAVA) -cp $(BIN) $(MAIN_PATRICIA_BINARY)

# =====================================================
#                 NETTOYAGE
# =====================================================

clean:
	@echo "🧹 Nettoyage..."
	rm -rf $(BIN)

rebuild: clean compile

.PHONY: all compile run-numeric run-trie run-patricia-binary clean rebuild
