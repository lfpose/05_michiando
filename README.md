# MichiAndo 🐱📸

A minimal cat photo collection app with lo-fi aesthetic. Capture street cats and collect them as polaroids in your personal room.

## Ralph - Automated Implementation

This project uses **Ralph** - an automated implementation approach using AI agents in a loop.

### Quick Start with Ralph

```bash
# Make sure you have amp installed and authenticated
# Visit https://ampcode.com/settings for setup instructions

# Make sure you're in the project directory
cd /Users/lucaspose/workspaces/05_michiando

# Run Ralph to implement the entire app step by step
./ralph.sh
```

Ralph will:
- Use `amp -x` (execute mode) for automated implementation
- Read the implementation plan in `/plan/`
- Follow the guidelines in `AGENTS.md` 
- Implement one step at a time
- Make meaningful commits after each step
- Update progress tracking automatically
- Continue until the MVP is complete

**Requirements:**
- [Amp CLI](https://ampcode.com) installed and authenticated
- Node.js for Expo development
- iOS Simulator or Android Emulator for testing

### Manual Development

If you prefer manual implementation:

1. Read `AGENTS.md` for development guidelines
2. Follow the plan in `/plan/` directory sequentially
3. Refer to specs in `/specs/` for detailed requirements
4. Test each step before moving to the next

### Project Structure

```
├── plan/           # 20-step implementation plan
├── specs/          # Detailed feature specifications  
├── AGENTS.md       # Development guidelines and current status
├── ralph.sh        # Automated implementation script
└── src/            # Source code (created during implementation)
```

### Tech Stack

- **Expo** managed workflow
- **TypeScript** with strict mode
- **React Navigation** 
- **AsyncStorage** for metadata
- **FileSystem** for photos
- **expo-camera** for capture

### MVP Features

- 📸 Capture cat photos with camera
- 🏷️ Name your cats (or skip to "Unnamed Cat")
- 🖼️ View photos as polaroids on a room wall
- 👀 Tap photos for detail view
- 🗑️ Delete photos you don't want
- 💾 Everything stored locally (no cloud)

Built with ❤️ for cat lovers everywhere.
