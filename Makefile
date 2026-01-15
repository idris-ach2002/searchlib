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

# Hashage Parfait (structure spéciale, test dédié)
MAIN_PERFECT = test.MainPerfectHashTest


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


run-perfect: compile
	@echo "🧮 Exécution — Hachage parfait"
	$(JAVA) -cp $(BIN) $(MAIN_PERFECT)


#         LANCEMENT DU PIPELINE de TESTS A LA FOIS


# =====================================================
#          EXÉCUTION COMPLÈTE — TOUS LES TESTS
# =====================================================

run-all: compile
	@echo ""
	@echo ""
	@echo ""
	@echo ""
	@echo "====================================================="
	@echo "        🚀 DÉBUT DES TESTS — STRUCTURES NUMÉRIQUES"
	@echo "====================================================="
	$(JAVA) -cp $(BIN) $(MAIN_NUMERIC)

	@echo ""
	@echo ""
	@echo ""
	@echo ""
	@echo "====================================================="
	@echo "        🔤 DÉBUT DES TESTS — STRUCTURES LEXICALES"
	@echo "====================================================="
	$(JAVA) -cp $(BIN) $(MAIN_TRIE)

	@echo ""
	@echo ""
	@echo ""
	@echo ""
	@echo "====================================================="
	@echo "        🧬 TEST — PATRICIA TRIE BINAIRE"
	@echo "====================================================="
	$(JAVA) -cp $(BIN) $(MAIN_PATRICIA_BINARY)

	@echo ""
	@echo ""
	@echo ""
	@echo ""
	@echo "====================================================="
	@echo "        🧮 TEST — HACHAGE PARFAIT"
	@echo "====================================================="
	$(JAVA) -cp $(BIN) $(MAIN_PERFECT)

	@echo ""
	@echo ""
	@echo ""
	@echo ""
	@echo "====================================================="
	@echo "        ✅ FIN DE TOUS LES TESTS"
	@echo "====================================================="


# =====================================================
#                 NETTOYAGE
# =====================================================

clean:
	@echo "🧹 Nettoyage..."
	rm -rf $(BIN)

rebuild: clean compile

.PHONY: all compile run-numeric run-trie run-patricia-binary clean rebuild
