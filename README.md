# FinTrack – Financial Data Analysis & Visualization System

## Overview

FinTrack is a Java-based financial analysis application that ingests, processes, and visualizes market data across multiple asset classes. It is designed as a data-driven system that transforms raw financial data into structured insights using statistical analysis and trend modeling.

---

## Key Features

### Data Ingestion & Processing

* Integrated external and local JSON datasets for financial assets
* Built structured data pipelines for parsing and transforming raw data
* Supported multiple asset classes including commodities, currencies, and indices

### Analytical Engine

* Implemented statistical calculations including:

  * Percentage change
  * Standard deviation
  * Trend detection using regression-based analysis
* Designed logic for multi-timeframe analysis (1D → 5Y)

### Visualization Layer

* Developed dynamic graph-based visualizations for trend analysis
* Enabled comparative analysis across timeframes and asset categories

### System Design

* Modular architecture separating:

  * Data handling
  * Processing logic
  * UI layer (Java Swing)
* Designed for extensibility (new assets and datasets can be added easily)

---

## Tech Stack

* **Language:** Java
* **Data Handling:** JSON (Jackson library)
* **UI:** Java Swing
* **Architecture:** Layered (Data → Logic → Presentation)

---

## What This Project Demonstrates

* Ability to design **data-driven systems**
* Understanding of **backend logic and data pipelines**
* Application of **mathematical modeling for trend analysis**
* Handling of **real-world structured data formats (JSON APIs)**

---

## Future Improvements

* Migrate backend to Spring Boot (REST API architecture)
* Replace local datasets with live API streaming
* Add authentication and user-specific portfolios
* Deploy as a web-based dashboard
