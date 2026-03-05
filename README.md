# SelfCodedPlugin1

A Minecraft 1.19.3 Paper plugin built with Maven and Java 17.

## Prerequisites

- [Java 17 JDK](https://adoptium.net/)
- [Apache Maven](https://maven.apache.org/download.cgi)

## VS Code Setup

This project is configured for use in [Visual Studio Code](https://code.visualstudio.com/).

### Recommended Extensions

When you open this project in VS Code, you will be prompted to install the recommended extensions:

- **Extension Pack for Java** (`vscjava.vscode-java-pack`) – Provides full Java language support, debugging, testing, and project management.
- **Maven for Java** (`vscjava.vscode-maven`) – Integrates Maven lifecycle and goals directly into VS Code.

You can also install them manually from the Extensions view (`Ctrl+Shift+X`) or via the command palette:

```
ext install vscjava.vscode-java-pack
ext install vscjava.vscode-maven
```

### Opening the Project

1. Open the repository root folder in VS Code (`File → Open Folder`).
2. VS Code will automatically detect the `pom.xml` and configure the Java project.
3. Accept any prompts to install recommended extensions.

### Building

Use the Maven sidebar (`Explorer → Maven`) to run goals, or open a terminal and run:

```bash
mvn package
```

The compiled plugin JAR will be placed in the `target/` directory.