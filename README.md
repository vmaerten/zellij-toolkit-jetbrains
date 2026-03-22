<p align="center">
  <strong>Zellij Toolkit for JetBrains</strong>
</p>

<p align="center">
  Complete Zellij development toolkit: code completion, validation, color preview, and live templates for config and layout files.
</p>

<p align="center">
  <a href="https://github.com/vmaerten/zellij-toolkit-jetbrains/blob/main/LICENSE">
    <img src="https://img.shields.io/github/license/vmaerten/zellij-toolkit-jetbrains?style=flat-square&color=ab47bc" alt="License">
  </a>
  <img src="https://img.shields.io/badge/Zellij-0.41+-ab47bc?style=flat-square" alt="Zellij">
  <img src="https://img.shields.io/badge/KDL-v1-ab47bc?style=flat-square" alt="KDL v1">
  <img src="https://img.shields.io/badge/IntelliJ-2025.1+-ab47bc?style=flat-square" alt="IntelliJ 2025.1+">
</p>

<p align="center">
  The first dedicated JetBrains plugin for Zellij. No more trial-and-error config editing.
</p>

<br>

## Features

### Config Completions

> Smart completions for all 30+ config options with type hints, default values, and documentation.

Context-aware suggestions at top level: options like `default_shell`, `theme`, `mouse_mode`, plus block keywords (`keybinds`, `themes`, `ui`). Boolean options suggest `true`/`false`, enum options suggest valid values.

### Keybind & Action Completions

> Context-aware completions inside keybind blocks. Suggests modes, bind syntax, and all 55+ actions with parameter hints.

Inside `keybinds {}`, the plugin suggests all 14 modes + shared blocks. Inside `bind {}`, it suggests all Zellij actions (`SwitchToMode`, `NewPane`, `MoveFocus`, etc.) with their parameters.

### Hover Documentation

> Hover over any option, action, or mode to see description, valid values, examples, and links to Zellij docs.

Documentation is shown for config options, actions, keybind modes, layout elements, built-in plugins, theme colors, and keywords like `bind`/`unbind`.

### Diagnostics & Validation

> Catch errors before launching Zellij. Validates option names, value types, mode names, action names, and hex colors.

Real-time annotations for:
- Unknown top-level options
- Invalid keybind mode names
- Unknown actions in bind blocks
- Invalid hex color format (expects `#RRGGBB`)
- Unknown theme color properties

### Theme Color Preview

> Inline color decorators for hex values in theme definitions, with JetBrains' native color picker.

Hex colors (`#RRGGBB`) in theme blocks show a color gutter icon. Click to open the color picker and edit visually.

### Live Templates

> 11 live templates for common Zellij patterns — type the prefix and press Tab.

### What's Covered

| Area | Count | Details |
|------|-------|---------|
| Config options | 30+ | All documented options with types and defaults |
| Actions | 55+ | Full action set with parameters |
| Modes | 14 | All keybind modes including shared/tmux |
| Layout elements | 15 | Pane, tab, templates, swap layouts |
| Built-in plugins | 9 | tab-bar, status-bar, strider, etc. |
| Theme colors | 11 | fg, bg, and all ANSI colors |

### Live Templates

| Prefix | Description |
|--------|-------------|
| `zellij-config` | Full configuration template |
| `zellij-theme` | Theme definition with all 11 colors |
| `zellij-keybind` | Keybinding mode block |
| `zellij-layout` | Basic layout with status bars |
| `zellij-layout-split` | Split pane layout |
| `zellij-layout-tabs` | Multi-tab layout |
| `zellij-plugin` | Plugin configuration |
| `zellij-shared-binds` | Shared keybindings block |
| `bind` | Single keybinding statement |
| `pane-command` | Pane running a specific command |
| `zellij-swap-tiled` | Swap tiled layout with stacked panes |

<br>

## Installation

**JetBrains Marketplace** (coming soon):

1. Open your JetBrains IDE (IntelliJ IDEA, WebStorm, GoLand, etc.)
2. Go to **Settings** > **Plugins** > **Marketplace**
3. Search for **"Zellij Toolkit"**
4. Click **Install**

**Install from Disk:**

1. Download the latest `.zip` from [Releases](https://github.com/vmaerten/zellij-toolkit-jetbrains/releases)
2. Go to **Settings** > **Plugins** > **⚙️** > **Install Plugin from Disk...**
3. Select the downloaded `.zip` file

<br>

## File Detection

The plugin automatically activates for:
- Files in `~/.config/zellij/` directory
- Files in any directory containing `zellij` in the path
- Files named `config.kdl` or `layout.kdl`
- Any `.kdl` file with `// zellij` marker comment in the first 5 lines
- Any `.kdl` file containing 2+ Zellij-specific keywords

Use the **"Set as Zellij Config"** action (right-click > Zellij) to manually activate on any `.kdl` file.

<br>

## Configuration

| Setting | Default | Description |
|---------|---------|-------------|
| Zellij binary path | `"zellij"` | Path to Zellij binary executable |
| Enable validation | `true` | Show real-time validation errors |
| Enable color decorators | `true` | Show inline color previews for hex colors |

Configure in **Settings** > **Tools** > **Zellij Toolkit**.

<br>

## Building from Source

```bash
git clone https://github.com/vmaerten/zellij-toolkit-jetbrains.git
cd zellij-toolkit-jetbrains
./gradlew buildPlugin
```

The plugin zip will be in `build/distributions/`.

To test in a sandbox IDE:

```bash
./gradlew runIde
```

**Requirements:** JDK 21+

<br>

## License

[MIT](LICENSE)

---

<p align="center">
  Inspired by <a href="https://github.com/atoolz/zellij-vscode-toolkit">zellij-vscode-toolkit</a>
</p>
