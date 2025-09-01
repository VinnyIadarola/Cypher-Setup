
# Java compiler and flags
JAVAC = javac
JAVA = java
JFLAGS = --module-path lib\JavaFX\javafx-sdk-24.0.2\lib --add-modules=javafx.controls,javafx.fxml

JAR = jar
JARFLAGS = cfm

JPACKAGE = jpackage
PACKAGEFLAGS = --java-options --module-path=C:\javafx-sdk-22\lib --add-modules=javafx.controls,javafx.fxml


# Source and output directories
SRC_DIR = src\main\java
BIN_DIR = bin

EXE_DIR = exe_files

# Find all Java source files
SOURCES = $(shell dir /b /s $(SRC_DIR)\*.java)

# Main class
MAIN_CLASS = Launcher

all: compile resources

compile:
	@if not exist $(BIN_DIR) mkdir $(BIN_DIR)
	$(JAVAC) $(JFLAGS) $(SOURCES) -d $(BIN_DIR)

resources:
	@if exist src\main\resources xcopy /E /I /Y src\main\resources\* $(BIN_DIR)\

run:
	$(JAVA) $(JFLAGS) -cp $(BIN_DIR) $(MAIN_CLASS)

clean:
	@if exist $(BIN_DIR) rmdir /s /q $(BIN_DIR)



jar:
	@if not exist $(EXE_DIR) mkdir $(EXE_DIR)
	$(JAR) $(JARFLAGS) $(EXE_DIR)\CypherSetups.jar $(EXE_DIR)\MANIFEST.MF -C $(BIN_DIR) .

clean-jar:
	@if exist $(EXE_DIR)\CypherSetups.jar del $(EXE_DIR)\CypherSetups.jar


JPACKAGE = jpackage

app-image:
	$(JPACKAGE) \
		--name "Cypher Setup App Image" \
		--input $(EXE_DIR) \
		--main-jar CypherSetups.jar \
		--main-class Launcher \
		--type app-image \
		--icon $(EXE_DIR)\icon.ico \
		--module-path lib\JavaFX\javafx-jmods-24.0.2 \
		--add-modules javafx.controls,javafx.fxml \
		--win-console \
		--java-options "-Dprism.verbose=true"


clean-app:
	@if exist "Cypher Setups App Image" rmdir /s /q "Cypher Setups App Image"

win-installer:
	$(JPACKAGE) \
		--name "Cypher Setups" \
		--input $(EXE_DIR) \
		--main-jar CypherSetups.jar \
		--main-class Launcher \
		--type exe \
		--icon $(EXE_DIR)\icon.ico \
		--module-path lib\JavaFX\javafx-jmods-24.0.2 \
		--add-modules javafx.controls,javafx.fxml \
		--win-menu \
		--win-shortcut \
		--dest $(EXE_DIR)

clean-installer:
	@if exist $(EXE_DIR)\"Cypher Setups-1.0.exe" del $(EXE_DIR)\"Cypher Setups-1.0.exe"


total-installer: clean clean-jar clean-installer all jar win-installer
	@echo Full installer build finished.

total-clean: clean clean-jar clean-installer clean-app
	@echo Full clean complete