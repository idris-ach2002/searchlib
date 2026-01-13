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

# Tous les fichiers .java du projet
SOURCES = $(shell find $(SRC_MAIN) $(SRC_TEST) -name "*.java")

# =====================================================
#               CLASSES MAIN
# =====================================================

# Structures de recherche numériques (int)
MAIN_NUMERIC = test.MainTest

# Structures lexicales (Trie, Patricia, Briandais)
MAIN_TRIE = test.MainTrieTest

# (Optionnel, futur)
# MAIN_BENCH = test.MainBenchmark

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
	@echo "🔤 Exécution — Structures lexicales (Tries)"
	$(JAVA) -cp $(BIN) $(MAIN_TRIE)

# run-bench: compile
#	@echo "📊 Exécution — Benchmarks"
#	$(JAVA) -cp $(BIN) $(MAIN_BENCH)

# =====================================================
#                 NETTOYAGE
# =====================================================

clean:
	@echo "🧹 Nettoyage..."
	rm -rf $(BIN)

rebuild: clean compile

.PHONY: all compile run-numeric run-trie clean rebuild
