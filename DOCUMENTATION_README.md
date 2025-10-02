# License Management System - Documentation Guide

## 📚 Available Documentation

This project includes comprehensive documentation covering system architecture, implementation details, and visual diagrams.

### Documentation Files

1. **SYSTEM_DOCUMENTATION.md** - Complete technical documentation
2. **CLASS_DIAGRAM.md** - Mermaid diagram source code
3. **VIEW_DIAGRAMS.html** - Interactive diagram viewer (open in browser)
4. **generate-diagrams.sh** - Script to generate PNG images from diagrams

---

## 🚀 Quick Start - View Diagrams

### Option 1: Interactive HTML Viewer (Recommended)

Open the HTML file in your web browser:

```bash
cd /Users/langton/Work/Allan
open VIEW_DIAGRAMS.html
# or on Linux: xdg-open VIEW_DIAGRAMS.html
# or on Windows: start VIEW_DIAGRAMS.html
```

This will open an interactive page with all diagrams rendered beautifully. You can:
- Navigate between different diagrams
- Right-click to save diagrams as images
- View on any device with a modern browser

### Option 2: GitHub Rendering

Upload `CLASS_DIAGRAM.md` to GitHub, and the diagrams will automatically render. GitHub natively supports Mermaid diagrams!

### Option 3: Mermaid Live Editor

1. Open https://mermaid.live in your browser
2. Open `CLASS_DIAGRAM.md`
3. Copy any diagram code block (between \`\`\`mermaid and \`\`\`)
4. Paste into Mermaid Live Editor
5. Export as PNG, SVG, or PDF

### Option 4: VS Code

1. Install the "Markdown Preview Mermaid Support" extension
2. Open `CLASS_DIAGRAM.md` in VS Code
3. Press `Cmd/Ctrl + Shift + V` to preview
4. All diagrams will render inline

### Option 5: Generate PNG Images

If you want to generate actual PNG image files:

```bash
# Install mermaid-cli (one-time setup)
npm install -g @mermaid-js/mermaid-cli

# Run the generation script
cd /Users/langton/Work/Allan
./generate-diagrams.sh
```

This will create a `diagrams/` directory with PNG files:
- `domain-model.png`
- `component-diagram.png`
- `sequence-create-license.png`
- `sequence-authentication.png`
- `database-schema.png`
- `architecture-layers.png`
- `deployment-diagram.png`

---

## 📖 Documentation Contents

### SYSTEM_DOCUMENTATION.md

Comprehensive technical documentation covering:

#### 1. System Overview
- Key features and capabilities
- Technology stack (Spring Boot, React, PostgreSQL)
- System architecture diagram

#### 2. Architecture
- Layered architecture explanation
- Component responsibilities
- System flow diagrams

#### 3. Domain Model
- Entity hierarchy (License, CTL, PRSL)
- Single Table Inheritance pattern
- User entity and roles

#### 4. Backend Components
- **Controllers**: REST API endpoints
  - AuthController
  - LicenseController
  - ReportController
- **Services**: Business logic
  - LicenseService
  - ReportingService
  - EmailNotificationService
  - JwtService
- **Repositories**: Data access
- **Security**: JWT authentication & authorization

#### 5. Frontend Components
- Page components (Login, Dashboard, Licenses, etc.)
- State management (AuthContext)
- API services

#### 6. Authentication & Authorization
- Login flow
- JWT token handling
- Role-based access control (ADMIN, ANALYST, VIEWER)
- Password security (BCrypt)

#### 7. API Endpoints
- Complete REST API reference
- Request/response examples
- Query parameters

#### 8. Business Logic
- Years before expiry calculation
- Application fee adjustment
- License comparison
- Email notifications

#### 9. Data Flow
- Create license flow
- Generate report flow
- Step-by-step execution

#### 10. Deployment
- Docker Compose setup
- Environment variables
- Database schema
- Starting/stopping the application

#### 11. Demo Credentials
- User accounts and roles
- Sample license data

#### 12. Error Handling
- Backend exception handling
- Frontend error handling

#### 13. Performance Considerations
- Connection pooling
- Lazy loading
- Caching strategies

#### 14. Security Best Practices
- Password storage
- JWT secrets
- HTTPS, CORS, input validation

#### 15. Testing
- Unit testing strategy
- Integration testing
- E2E testing

#### 16. Future Enhancements
- Planned features
- Improvement areas

#### 17. Troubleshooting
- Common issues and solutions
- Logs and monitoring

### CLASS_DIAGRAM.md

Contains 7 different diagram types:

#### 1. Domain Model Class Diagram
- Complete class structure
- All entities, DTOs, services, controllers
- Relationships and dependencies
- Method signatures

#### 2. Component Diagram
- High-level system components
- Layer interactions
- External service integration

#### 3. Sequence Diagram - Create License
- Step-by-step license creation flow
- From user input to database persistence
- All intermediate components

#### 4. Sequence Diagram - User Authentication
- Login process
- JWT token generation
- Success and failure paths

#### 5. Database Schema (ERD)
- Table structures
- Primary keys, foreign keys
- Relationships

#### 6. Architecture Layers Diagram
- Presentation layer
- Security layer
- Business logic layer
- Data access layer
- Domain layer
- Infrastructure

#### 7. Deployment Diagram
- Docker containers
- Network configuration
- Port mappings

---

## 🎨 Diagram Features

### What the Diagrams Show

**Domain Model**:
- License hierarchy (abstract License → CTL, PRSL)
- Single Table Inheritance pattern
- All service methods and their signatures
- DTO layer
- Repository interfaces
- Controller endpoints

**Component Diagram**:
- Frontend React components
- Backend Spring Boot layers
- PostgreSQL database
- SMTP email service
- Component interactions

**Sequence Diagrams**:
- Chronological flow of operations
- Actor interactions
- Request/response patterns
- Alternative paths (success/failure)

**Database Schema**:
- Tables and their columns
- Data types
- Constraints
- Relationships

**Architecture Layers**:
- Separation of concerns
- Dependency direction
- Layer responsibilities

**Deployment**:
- Container architecture
- Network topology
- Port exposure

---

## 💡 Tips for Reading Diagrams

### Class Diagrams
- **Boxes**: Represent classes/interfaces
- **Lines with arrows**: Show relationships
  - Solid line with hollow arrow: Inheritance (extends)
  - Dashed line with hollow arrow: Implementation (implements)
  - Dashed line with filled arrow: Dependency (uses)
- **Stereotypes**: <<abstract>>, <<interface>>, <<entity>>
- **+**: Public method/field
- **-**: Private method/field

### Sequence Diagrams
- **Time flows downward**
- **Vertical lines**: Object lifelines
- **Horizontal arrows**: Method calls
- **Dashed arrows**: Return values
- **alt boxes**: Conditional logic (if/else)

### Component Diagrams
- **Boxes**: Components
- **Arrows**: Dependencies
- **Subgraphs**: Logical groupings

### ERD (Entity Relationship Diagrams)
- **Boxes**: Tables
- **Lines**: Relationships
- **||--o{**: One-to-many relationship

---

## 🔍 Searching Documentation

### Find Specific Topics

```bash
# Search in documentation
grep -r "JWT" SYSTEM_DOCUMENTATION.md

# Search for specific class
grep -r "LicenseService" CLASS_DIAGRAM.md

# Find all API endpoints
grep "POST\|GET\|PUT\|DELETE" SYSTEM_DOCUMENTATION.md
```

### Quick Reference

| Looking for... | Check... |
|----------------|----------|
| How to run the app | SYSTEM_DOCUMENTATION.md → Deployment section |
| API endpoints | SYSTEM_DOCUMENTATION.md → API Endpoints section |
| Class structure | CLASS_DIAGRAM.md → Domain Model diagram |
| Authentication flow | CLASS_DIAGRAM.md → Sequence diagram |
| Database schema | CLASS_DIAGRAM.md → Database Schema |
| Business logic | SYSTEM_DOCUMENTATION.md → Business Logic section |
| Demo credentials | SYSTEM_DOCUMENTATION.md → Demo Credentials |
| Troubleshooting | SYSTEM_DOCUMENTATION.md → Troubleshooting section |

---

## 📱 Mobile Viewing

For viewing on mobile devices:

1. **HTML Viewer**: Best option - just open `VIEW_DIAGRAMS.html` on your phone
2. **GitHub**: Upload files and view on GitHub mobile app
3. **Mermaid Live**: Use mobile browser to access mermaid.live

---

## 🛠️ Customizing Diagrams

### Edit Diagram Code

1. Open `CLASS_DIAGRAM.md`
2. Find the diagram you want to edit (between \`\`\`mermaid tags)
3. Modify the Mermaid syntax
4. View changes in:
   - Mermaid Live Editor (instant preview)
   - VS Code with Mermaid extension
   - Regenerate HTML file

### Diagram Syntax Resources

- [Mermaid Documentation](https://mermaid.js.org/)
- [Class Diagram Syntax](https://mermaid.js.org/syntax/classDiagram.html)
- [Sequence Diagram Syntax](https://mermaid.js.org/syntax/sequenceDiagram.html)
- [ER Diagram Syntax](https://mermaid.js.org/syntax/entityRelationshipDiagram.html)

---

## 📤 Sharing Documentation

### For Colleagues

**Best options**:
1. Share the `VIEW_DIAGRAMS.html` file - works offline!
2. Upload to GitHub repository
3. Export diagrams as PNG and share images

### For Presentations

1. Open `VIEW_DIAGRAMS.html` in browser
2. Right-click on any diagram → "Save image as..."
3. Use in PowerPoint, Google Slides, etc.

Or use the PNG generation script:
```bash
./generate-diagrams.sh
# Share images from the diagrams/ directory
```

### For Documentation Portal

All Markdown files can be integrated into:
- GitBook
- MkDocs
- Docusaurus
- Jekyll
- Any Markdown-based documentation tool

---

## ❓ FAQ

### Q: Why are there multiple ways to view diagrams?
**A**: Different tools suit different needs:
- HTML file: Best for offline viewing
- GitHub: Best for version control
- Mermaid Live: Best for editing
- PNG files: Best for presentations
- VS Code: Best for developers

### Q: Can I edit the diagrams?
**A**: Yes! Edit the Mermaid code in `CLASS_DIAGRAM.md`. The syntax is straightforward and well-documented.

### Q: Do I need internet to view diagrams?
**A**:
- `VIEW_DIAGRAMS.html`: Needs internet (loads Mermaid from CDN)
- PNG files (after generation): No internet needed
- VS Code preview: No internet needed (extension must be installed first)

### Q: How do I print the documentation?
**A**:
- Open `VIEW_DIAGRAMS.html` in browser and use Print function
- Or generate PNG files and print those
- Or open Markdown files in VS Code and print preview

### Q: Can I use these diagrams in my thesis/report?
**A**: Yes! Generate PNG/SVG files and cite appropriately. The diagrams are part of this project.

---

## 🆘 Getting Help

### If Diagrams Don't Render

1. **HTML file**: Make sure you're opening in a modern browser (Chrome, Firefox, Safari, Edge)
2. **GitHub**: Push to repository and check if Mermaid feature is enabled
3. **VS Code**: Install "Markdown Preview Mermaid Support" extension
4. **Script fails**: Check if Node.js and npm are installed

### If Documentation is Unclear

1. Check the specific section in `SYSTEM_DOCUMENTATION.md`
2. Look at related diagrams in `CLASS_DIAGRAM.md`
3. View the actual source code in the project
4. Use the troubleshooting section

---

## 📝 Documentation Maintenance

### Keeping Documentation Updated

When you make code changes, update:

1. **Class diagrams**: If you add/modify classes
2. **Sequence diagrams**: If you change flows
3. **Database schema**: If you modify tables
4. **API documentation**: If you add/modify endpoints
5. **Configuration**: If you change environment variables

### Regenerating Diagrams

After editing `CLASS_DIAGRAM.md`:

```bash
# Regenerate HTML
# (No action needed - just refresh browser)

# Regenerate PNG files
./generate-diagrams.sh
```

---

## 🎯 Next Steps

1. ✅ Start by opening `VIEW_DIAGRAMS.html` in your browser
2. ✅ Read through `SYSTEM_DOCUMENTATION.md` for detailed explanations
3. ✅ Refer to diagrams while exploring the codebase
4. ✅ Use API documentation for integration work
5. ✅ Check troubleshooting section if issues arise

---

## 📞 Support

For questions about:
- **System functionality**: See SYSTEM_DOCUMENTATION.md
- **Architecture**: See CLASS_DIAGRAM.md
- **Deployment**: See SYSTEM_DOCUMENTATION.md → Deployment
- **API usage**: See SYSTEM_DOCUMENTATION.md → API Endpoints

---

**Last Updated**: 2025-10-02
**Version**: 1.0.0
**Maintainer**: Development Team
