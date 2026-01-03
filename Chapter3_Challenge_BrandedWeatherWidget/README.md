# Urban Pulse Labs Weather Widget

## Company Choice: Urban Pulse Labs
**Industry:** Smart City Technology & Urban Analytics  
**Brand Values:** Innovative, Data-Driven, Urban, Connected  
**Target Users:** City planners, commuters, urban residents  
**Mission:** Transforming how cities interact with environmental data

I chose **Urban Pulse Labs** because it offers a modern, tech-forward aesthetic that allows for a sleek UI design. The focus on data and connectivity provides an opportunity to display relevant urban metrics like commute impact and UV index, which are practical for city dwellers.

## Design Rationale

### 1. Color Palette
*   **Primary:** Dark Grey/Blue (`#2c3e50`, `#34495e`) - Represents the urban environment (concrete, asphalt, night sky) and provides a high-contrast background for data.
*   **Secondary:** Tech Blue (`#3498db`, `#2980b9`) - Used for interactive elements and highlights, symbolizing technology, connectivity, and trust.
*   **Accent:** Vibrant Red (`#e74c3c`) - Used for the temperature display to make the most critical data point pop against the dark background.

### 2. Typography Strategy
*   **Font Family:** "Segoe UI", "Roboto", sans-serif.
*   **Justification:** A clean, sans-serif font is essential for a "Modern, sleek, tech-forward" brand. It ensures high legibility on digital screens and mimics the typography often found in modern mobile apps and smart city dashboards.

### 3. Layout
*   **Structure:** A `BorderPane` layout divides the application into logical sections (Header, Content, Footer).
*   **Top:** Prominent city name and input field for quick location changes.
*   **Center:** The core data (Temperature, Condition) is central. The "Pulse Node" shape reinforces the brand identity. Additional urban metrics (Commute, UV, Transit) are stacked below.
*   **Bottom:** A 3-day forecast provides forward-looking data in a structured row.

## Reflection

### 1. Brand Alignment
The design reflects **Urban Pulse Labs** by using a dark mode aesthetic common in developer tools and data dashboards. The "Pulse Node" animation visualizes the "Connected" value. Including "Commute Impact" and "Transit" status directly addresses the needs of the target users (commuters and urban residents), moving beyond just generic weather data.

### 2. CSS Architecture
External CSS is crucial for separating the visual design from the logical structure. If I were to switch this application to "EcoLife Solutions," I wouldn't need to rewrite the Java code structure significantly. I could simply swap the `style.css` file to change the colors to greens/browns and the fonts to something more organic. This makes the application themeable and maintainable.

### 3. Integration Challenge
The most challenging part was balancing the "Data-Rich" value with a clean UI. It's easy to clutter the screen with too much information. I solved this by grouping the secondary metrics (Commute, UV, Transit) into a compact list with a distinct visual style (semi-transparent background) to separate them from the primary temperature display.

## How to Run
1.  Ensure you have Java 17+ and Maven installed.
2.  Run `mvn clean javafx:run` from the project root.
