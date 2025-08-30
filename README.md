# Knit Dependency Visualization Plugin

A powerful IntelliJ IDEA plugin for visualizing, analyzing, and optimizing TikTok's Knit dependency injection framework projects. This tool provides clear, intuitive visual representations of dependency graphs, highlights potential issues, and offers actionable insights for improved code quality and maintainability.

## 🚀 Features

### 📊 Overview Dashboard
- **Live Metrics**: Real-time counts of components, providers, injections, and issues
- **Issue Preview**: Quick view of the first 5 issues with severity indicators
- **Timestamp Tracking**: Last refresh time for data freshness awareness
- **Health Summary**: At-a-glance project dependency health

### 🔍 Providers Analysis
- **Interactive Table**: Comprehensive view of all dependency providers
- **Smart Filtering**: Real-time search across type, qualifier, scope, and module
- **Details Panel**: In-depth information for selected providers
- **Source Navigation**: Double-click to jump directly to provider source code
- **Consumer Tracking**: Right-click to see all consumer sites
- **Quick Actions**: Copy provider types, navigate to source, view consumers

### 💉 Injections Monitoring
- **Injection Sites**: Complete view of all dependency injection points
- **Resolution Status**: Visual highlighting of unresolved injections
- **Source Mapping**: Direct links to injection site locations
- **Filtering**: Search by type, qualifier, site, or scope

### ⚠️ Issues Detection
- **Comprehensive Issue List**: All dependency-related problems in one view
- **Severity Indicators**: Warning and error categorization
- **Issue Categorization**: Unresolved dependencies, ambiguous providers, etc.
- **Quick Filtering**: Find specific issues fast

### 🔄 Real-Time Updates
- **Auto-Refresh**: Monitors `dependency-tree.json` for changes
- **Debounced Updates**: Intelligent 500ms delay to prevent rapid refreshes
- **Manual Refresh**: Force update via toolbar action
- **Live Metrics**: All tabs update automatically when data changes

## 🛠️ Installation

1. Build the plugin from source:
   ```bash
   ./gradlew buildPlugin
   ```

2. Install the generated plugin file in IntelliJ IDEA:
   - Go to `File > Settings > Plugins`
   - Click the gear icon and select "Install Plugin from Disk..."
   - Select the generated `.zip` file from `build/distributions/`

## 📋 Requirements

- IntelliJ IDEA 2024.1+ 
- Projects using TikTok's Knit dependency injection framework
- Generated `dependency-tree.json` files in `build/**/knit/` directory

## 🚦 Getting Started

### 1. Open Your Project
Open any project that uses Knit dependency injection in IntelliJ IDEA.

### 2. Locate the Tool Window
- Look for the "Knit" tool window on the right side of the IDE
- Or access it via `View > Tool Windows > Knit`

### 3. Generate Dependency Data
Ensure your project generates `dependency-tree.json` files:
```bash
# Your build process should create:
# build/knit/dependency-tree.json
```

### 4. Explore Your Dependencies
- **Overview**: Get a quick health check of your dependency graph
- **Providers**: Analyze all dependency providers and their relationships
- **Injections**: Review injection sites and resolution status
- **Issues**: Identify and fix dependency problems

## 📁 Data Format

The plugin expects `dependency-tree.json` files with the following structure:

```json
{
  "components": [
    {
      "fqName": "com.example.AppComponent",
      "module": ":app",
      "scope": "Singleton",
      "provides": ["com.example.Service"]
    }
  ],
  "providers": [
    {
      "providedType": "com.example.Service",
      "fqName": "com.example.Module.provideService",
      "qualifiers": ["@Named(\"api\")"],
      "scope": "Singleton",
      "module": ":app",
      "sourceFile": "src/com/example/Module.kt",
      "line": 10,
      "consumerCount": 3
    }
  ],
  "injections": [
    {
      "site": "com.example.Client.service",
      "type": "com.example.Service",
      "qualifier": "@Named(\"api\")",
      "scope": "Activity",
      "provider": "com.example.Module.provideService",
      "sourceFile": "src/com/example/Client.kt",
      "line": 20
    }
  ],
  "issues": [
    {
      "severity": "WARNING",
      "code": "unresolved",
      "message": "No provider for com.example.Missing",
      "locationFqName": "com.example.Client.missing"
    }
  ]
}
```

## 🎯 Usage Tips

### Quick Navigation
- **Double-click** any provider row to jump to its source code
- **Right-click** for context menu with additional actions
- Use **Ctrl+F** in any tab for quick filtering

### Identifying Issues
- **Red highlighting**: Unresolved injections in the Injections tab
- **Orange highlighting**: Unresolved/ambiguous issues in the Issues tab
- **Overview metrics**: Quick issue count in the Overview tab

### Productivity Shortcuts
- **Copy provider types**: Right-click → "Copy Provided Type"
- **View consumers**: Right-click → "Show Consumers"
- **Manual refresh**: Click the refresh button in the toolbar

## 🔧 Development

### Building from Source
```bash
git clone <repository-url>
cd TechJam_2025
./gradlew buildPlugin
```

### Running in Development
```bash
./gradlew runIde
```

### Testing
Create a minimal test project with the required directory structure:
```
minimal_test_project/
  build/
    knit/
      dependency-tree.json
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 📄 License

This project is part of the TikTok TechJam 2025 hackathon.

## 🙏 Acknowledgments

- TikTok's Knit dependency injection framework team
- IntelliJ Platform SDK documentation and community
- TechJam 2025 organizers and participants

---

**Made with ❤️ for the TikTok TechJam 2025 hackathon**
