JAVAC      ?= javac
JAVA       ?= java
JAVADOC    ?= javadoc

SRC_DIR    := src
BUILD_DIR  := build
ASSETS_DIR := assets
DOCS_DIR   := docs
MAIN_CLASS := Main

SOURCES := $(shell find $(SRC_DIR) -name '*.java')
ASSETS  := $(shell find $(ASSETS_DIR) -type f)

.PHONY: run build compile clean rebuild docs help

# Default target: build (if needed) and launch the game selector application
run: build
	$(JAVA) -cp $(BUILD_DIR) $(MAIN_CLASS)

# Compile all sources and copy assets into the build directory
build: $(BUILD_DIR)/.compiled $(BUILD_DIR)/.assets

compile: build

$(BUILD_DIR)/.compiled: $(SOURCES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) -encoding UTF-8 -d $(BUILD_DIR) $(SOURCES)
	@touch $@

$(BUILD_DIR)/.assets: $(ASSETS)
	@rm -rf $(BUILD_DIR)/$(ASSETS_DIR)
	@mkdir -p $(BUILD_DIR)
	@cp -R $(ASSETS_DIR) $(BUILD_DIR)/
	@touch $@

# Generate Javadoc documentation
docs:
	@mkdir -p $(DOCS_DIR)
	$(JAVADOC) -encoding UTF-8 -d $(DOCS_DIR) -sourcepath $(SRC_DIR) $(SOURCES)

# Remove compiled build artifacts
clean:
	rm -rf $(BUILD_DIR)

# Clean and recompile from scratch
rebuild: clean build

# Display available commands
help:
	@echo "Available targets:"
	@echo "  make          - Compile (if needed) and start the game launcher"
	@echo "  make run      - Compile (if needed) and start the game launcher"
	@echo "  make build    - Compile Java sources and copy assets into $(BUILD_DIR)/"
	@echo "  make rebuild  - Clean and recompile from scratch"
	@echo "  make clean    - Remove the $(BUILD_DIR)/ directory"
	@echo "  make docs     - Generate Javadoc documentation in $(DOCS_DIR)/"
	@echo "  make help     - Show this help message"
