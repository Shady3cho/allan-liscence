#!/bin/bash

# Script to generate visual diagrams from Mermaid code
# Prerequisites: Install mermaid-cli with: npm install -g @mermaid-js/mermaid-cli

echo "Generating class diagrams..."

# Create diagrams directory
mkdir -p diagrams

# Extract and generate each diagram
# Note: This requires the mermaid-cli (mmdc) to be installed

if ! command -v mmdc &> /dev/null
then
    echo "Error: mermaid-cli (mmdc) is not installed"
    echo "Please install it with: npm install -g @mermaid-js/mermaid-cli"
    echo ""
    echo "Alternative viewing options:"
    echo "1. View CLASS_DIAGRAM.md on GitHub (automatic rendering)"
    echo "2. Open https://mermaid.live and paste the diagram code"
    echo "3. Use VS Code with 'Markdown Preview Mermaid Support' extension"
    exit 1
fi

# Extract main class diagram
echo "Extracting Domain Model diagram..."
sed -n '/^```mermaid/,/^```/p' CLASS_DIAGRAM.md | head -n -1 | tail -n +2 > diagrams/domain-model.mmd

# Extract component diagram
echo "Extracting Component diagram..."
sed -n '/## Component Diagram/,/```$/p' CLASS_DIAGRAM.md | sed -n '/^```mermaid/,/^```/p' | head -n -1 | tail -n +2 > diagrams/component-diagram.mmd

# Extract sequence diagram - Create License
echo "Extracting Create License sequence diagram..."
sed -n '/## Sequence Diagram - Create License/,/^```$/p' CLASS_DIAGRAM.md | sed -n '/^```mermaid/,/^```/p' | head -n -1 | tail -n +2 > diagrams/sequence-create-license.mmd

# Extract sequence diagram - Authentication
echo "Extracting Authentication sequence diagram..."
sed -n '/## Sequence Diagram - User Authentication/,/^```$/p' CLASS_DIAGRAM.md | sed -n '/^```mermaid/,/^```/p' | head -n -1 | tail -n +2 > diagrams/sequence-authentication.mmd

# Extract database schema diagram
echo "Extracting Database Schema diagram..."
sed -n '/## Database Schema Diagram/,/^```$/p' CLASS_DIAGRAM.md | sed -n '/^```mermaid/,/^```/p' | head -n -1 | tail -n +2 > diagrams/database-schema.mmd

# Extract architecture layers diagram
echo "Extracting Architecture Layers diagram..."
sed -n '/## Architecture Layers Diagram/,/^```$/p' CLASS_DIAGRAM.md | sed -n '/^```mermaid/,/^```/p' | head -n -1 | tail -n +2 > diagrams/architecture-layers.mmd

# Extract deployment diagram
echo "Extracting Deployment diagram..."
sed -n '/## Deployment Diagram/,/^```$/p' CLASS_DIAGRAM.md | sed -n '/^```mermaid/,/^```/p' | head -n -1 | tail -n +2 > diagrams/deployment-diagram.mmd

# Generate PNG images
echo ""
echo "Generating PNG images..."

mmdc -i diagrams/domain-model.mmd -o diagrams/domain-model.png -b transparent -t dark
mmdc -i diagrams/component-diagram.mmd -o diagrams/component-diagram.png -b transparent -t dark
mmdc -i diagrams/sequence-create-license.mmd -o diagrams/sequence-create-license.png -b transparent -t dark
mmdc -i diagrams/sequence-authentication.mmd -o diagrams/sequence-authentication.png -b transparent -t dark
mmdc -i diagrams/database-schema.mmd -o diagrams/database-schema.png -b transparent -t dark
mmdc -i diagrams/architecture-layers.mmd -o diagrams/architecture-layers.png -b transparent -t dark
mmdc -i diagrams/deployment-diagram.mmd -o diagrams/deployment-diagram.png -b transparent -t dark

echo ""
echo "✓ Diagrams generated successfully in the 'diagrams' directory!"
echo ""
echo "Generated files:"
ls -lh diagrams/*.png
