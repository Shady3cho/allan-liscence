# License Management System - Class Diagram

This diagram illustrates the domain model for the License Management System, showing the inheritance relationship between the abstract `License` class and its concrete implementations: `CTL` (Cellular Telecommunications License) and `PRSL` (Public Radio Station License).

```mermaid
classDiagram
    class License {
        -Long id
        -String companyName
        -LocalDate issueDate
        -String gpsCoordinates
        -String email
        -BigDecimal applicationFee
        -BigDecimal licenseFee
        -Integer validityPeriodYears
        -BigDecimal annualFrequencyFee
        -BigDecimal annualContribution
        +int yearsBeforeExpiry()
        +void adjustApplicationFee(double percentage)
        +boolean equals(Object other)
    }

    class CTL {
        +CTL()
        +int yearsBeforeExpiry()
    }

    class PRSL {
        +int yearsBeforeExpiry()
    }

    License <|-- CTL
    License <|-- PRSL
```

## Implementation Notes

### License (Abstract Base Class)
- Implements single table inheritance pattern
- Contains all common license attributes
- Provides business logic methods:
  - `yearsBeforeExpiry()`: Calculates remaining validity years
  - `adjustApplicationFee(percentage)`: Adjusts fee by percentage
  - `equals(Object)`: Compares licenses based on all attributes

### CTL (Cellular Telecommunications License)
- **Validity**: Fixed at 15 years from issue date
- **Application Fee**: USD 800 (default)
- **License Fee**: USD 100,000,000 (default)
- **Annual Contribution**: USD 3,000 to Universal Services Fund
- **Annual Frequency Fee**: None (USD 0)

### PRSL (Public Radio Station License)
- **Validity**: Variable, specified in the license
- **Application Fee**: USD 350 (default)
- **License Fee**: USD 2,000,000 (default)
- **Annual Frequency Fee**: USD 2,000
- **Annual Contribution**: None (USD 0) to Universal Services Fund

## Business Rules

1. **Expiry Calculation**:
   ```
   yearsBeforeExpiry = max(0, validityYears - YEARS.between(issueDate, now))
   ```

2. **Fee Adjustment**:
   ```
   applicationFee *= (1 + percentage/100.0)
   ```

3. **Equality Comparison**: Licenses are equal if all attributes match, including type
