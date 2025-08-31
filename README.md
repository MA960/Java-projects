# FinTrack v1.3 - Complete Project

## Overview
FinTrack is a comprehensive financial asset tracking and analysis application that provides real-time statistics and visualizations for various financial assets including commodities, currencies, and stock indices. The application integrates a Java Swing frontend with a robust backend analytics engine.

## Features
- **Multiple Asset Types**: 
  - Commodities: Gold, Silver, Platinum
  - Currencies: USD/PKR, USD/AED
  - Stock Indices: S&P 500
- **Time-based Analysis**: View statistics across multiple timeframes (1 day, 1 week, 1 month, 6 months, 1 year, 5 years)
- **Daily Price Changes**: Monitor daily price fluctuations with color-coded indicators
- **Statistical Analysis**: Calculate standard deviation, percentage change, and trend indicators using regression line analysis
- **Interactive Graphs**: Visualize price trends with interactive line graphs
- **Conversion Rates**: View current conversion rates between commodities and currencies

## Opening in NetBeans
This project is structured as a native NetBeans project for immediate compatibility:

1. Open NetBeans IDE
2. Select File > Open Project
3. Navigate to the extracted FinTrack_Complete folder
4. Select the project folder and click "Open Project"
5. The project should open with all libraries already configured

## Running the Application
1. In NetBeans, right-click on the project in the Projects panel
2. Select "Run" or press F6
3. The application will compile and launch automatically

## Project Structure
- `src/main/java/` - Java source files
- `src/main/resources/` - JSON data files for all assets
- `lib/` - External libraries (Jackson JSON parser)

## Troubleshooting
If you encounter any issues:

1. **Missing libraries**: Verify that the lib folder contains all required JAR files
   - jackson-annotations-2.15.2.jar
   - jackson-core-2.15.2.jar
   - jackson-databind-2.15.2.jar
   - json-20230618.jar

2. **Project not recognized**: Ensure you're opening the project folder that contains the nbproject directory

3. **Compilation errors**: Right-click on the project > Properties > Libraries > Verify that all JARs are in the classpath

4. **Java version issues**: Right-click on the project > Properties > Sources > Ensure "Source/Binary Format" is set to JDK 11

5. **Resource file not found**: The application now uses an improved FileManager that searches for resource files in multiple locations. If you still encounter issues, check that all JSON files are in the src/main/resources directory.

## Included Assets
The project includes data files for:
- Gold (commodities_gold.json)
- Silver (commodities_silver.json)
- Platinum (commodities_platinum.json)
- USD/PKR exchange rate (currency_usd_pkr.json)
- USD/AED exchange rate (currency_usd_aed.json)
- S&P 500 index (index_sandp500.json)

All dropdowns in the UI will display these options and load the corresponding data.
