# Currency Converter API Documentation for UI Team

## Overview
This document provides comprehensive API documentation for the Currency Converter application. The API is built with Spring Boot and provides RESTful endpoints for currency conversion, exchange rates, and historical data.

**Base URL:** `http://localhost:8080/api/v1` (Development)
**Base URL:** `https://your-domain.com/api/v1` (Production)

---

## Authentication
Currently, the API does not require authentication. All endpoints are publicly accessible.

---

## API Endpoints

### 1. Currency Conversion

#### POST `/convert`
Convert an amount from one currency to another.

**Request:**
```http
POST /api/v1/convert
Content-Type: application/json

{
  "baseCurrency": "USD",
  "targetCurrency": "EUR", 
  "amount": 100.50
}
```

**Request Body Schema:**
```json
{
  "baseCurrency": "string (required, exactly 3 characters)",
  "targetCurrency": "string (required, exactly 3 characters)",
  "amount": "number (required, minimum 0.01, max 15 digits with 4 decimal places)"
}
```

**Validation Rules:**
- `baseCurrency`: Required, exactly 3 characters (e.g., "USD", "EUR")
- `targetCurrency`: Required, exactly 3 characters (e.g., "USD", "EUR")
- `amount`: Required, minimum value 0.01, maximum 15 digits with up to 4 decimal places

**Response (200 OK):**
```json
{
  "fromCurrency": "USD",
  "toCurrency": "EUR",
  "fromCurrencyName": "US Dollar",
  "toCurrencyName": "Euro",
  "fromSymbol": "$",
  "toSymbol": "€",
  "amount": 100.50,
  "convertedAmount": 85.23,
  "exchangeRate": 0.8480,
  "timestamp": "2025-08-02 14:30:45",
  "source": "external_api"
}
```

---

### 2. Currency Management

#### GET `/currencies`
Get a list of all active currencies supported by the system.

**Request:**
```http
GET /api/v1/currencies
```

**Response (200 OK):**
```json
[
  {
    "code": "USD",
    "name": "US Dollar",
    "symbol": "$",
    "active": true
  },
  {
    "code": "EUR",
    "name": "Euro",
    "symbol": "€",
    "active": true
  },
  {
    "code": "GBP",
    "name": "British Pound",
    "symbol": "£",
    "active": true
  }
]
```

#### GET `/currencies/{code}`
Get details of a specific currency by its code.

**Request:**
```http
GET /api/v1/currencies/USD
```

**Path Parameters:**
- `code`: Currency code (3 characters, e.g., "USD", "EUR")

**Response (200 OK):**
```json
{
  "code": "USD",
  "name": "US Dollar",
  "symbol": "$",
  "active": true
}
```

---

### 3. Exchange Rates

#### GET `/rates/{base}/{target}`
Get the latest exchange rate for a specific currency pair.

**Request:**
```http
GET /api/v1/rates/USD/EUR
```

**Path Parameters:**
- `base`: Base currency code (3 characters)
- `target`: Target currency code (3 characters)

**Response (200 OK):**
```json
{
  "id": 123,
  "baseCurrency": "USD",
  "targetCurrency": "EUR",
  "rate": 0.84800000,
  "source": "external_api",
  "lastUpdated": "2025-08-02T14:30:45",
  "createdAt": "2025-08-02T10:00:00",
  "updatedAt": "2025-08-02T14:30:45"
}
```

#### GET `/rates/history/{base}/{target}`
Get historical exchange rates for a currency pair within a date range.

**Request:**
```http
GET /api/v1/rates/history/USD/EUR?from=2025-07-01&to=2025-08-01
```

**Path Parameters:**
- `base`: Base currency code (3 characters)
- `target`: Target currency code (3 characters)

**Query Parameters:**
- `from`: Start date (ISO date format: YYYY-MM-DD)
- `to`: End date (ISO date format: YYYY-MM-DD)

**Response (200 OK):**
```json
[
  {
    "id": 120,
    "baseCurrency": "USD",
    "targetCurrency": "EUR",
    "rate": 0.84500000,
    "source": "external_api",
    "lastUpdated": "2025-07-01T10:00:00",
    "createdAt": "2025-07-01T10:00:00",
    "updatedAt": "2025-07-01T10:00:00"
  },
  {
    "id": 123,
    "baseCurrency": "USD",
    "targetCurrency": "EUR",
    "rate": 0.84800000,
    "source": "external_api",
    "lastUpdated": "2025-08-01T10:00:00",
    "createdAt": "2025-08-01T10:00:00",
    "updatedAt": "2025-08-01T10:00:00"
  }
]
```

---

### 4. Conversion History

#### GET `/history`
Get recent currency conversion history.

**Request:**
```http
GET /api/v1/history?limit=20
```

**Query Parameters:**
- `limit`: Number of records to return (optional, default: 10, maximum recommended: 100)

**Response (200 OK):**
```json
[
  {
    "id": 456,
    "fromCurrency": "USD",
    "toCurrency": "EUR",
    "amount": 100.50,
    "convertedAmount": 85.23,
    "exchangeRate": 0.84800000,
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0...",
    "createdAt": "2025-08-02T14:30:45",
    "updatedAt": "2025-08-02T14:30:45"
  }
]
```

#### GET `/history/{from}/{to}`
Get conversion history for a specific currency pair with pagination.

**Request:**
```http
GET /api/v1/history/USD/EUR?page=0&size=10
```

**Path Parameters:**
- `from`: Source currency code (3 characters)
- `to`: Target currency code (3 characters)

**Query Parameters:**
- `page`: Page number (0-based, optional, default: 0)
- `size`: Page size (optional, default: 10)

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 456,
      "fromCurrency": "USD",
      "toCurrency": "EUR",
      "amount": 100.50,
      "convertedAmount": 85.23,
      "exchangeRate": 0.84800000,
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0...",
      "createdAt": "2025-08-02T14:30:45",
      "updatedAt": "2025-08-02T14:30:45"
    }
  ],
  "pageable": {
    "sort": {
      "empty": true,
      "sorted": false,
      "unsorted": true
    },
    "offset": 0,
    "pageSize": 10,
    "pageNumber": 0,
    "paged": true,
    "unpaged": false
  },
  "last": true,
  "totalPages": 1,
  "totalElements": 1,
  "size": 10,
  "number": 0,
  "sort": {
    "empty": true,
    "sorted": false,
    "unsorted": true
  },
  "first": true,
  "numberOfElements": 1,
  "empty": false
}
```

---

## Data Models

### ConversionRequestDto
```typescript
interface ConversionRequestDto {
  baseCurrency: string;     // Required, 3 characters
  targetCurrency: string;   // Required, 3 characters  
  amount: number;          // Required, min 0.01, max 15 digits with 4 decimals
}
```

### ConversionResponseDto
```typescript
interface ConversionResponseDto {
  fromCurrency: string;
  toCurrency: string;
  fromCurrencyName: string;
  toCurrencyName: string;
  fromSymbol: string;
  toSymbol: string;
  amount: number;
  convertedAmount: number;
  exchangeRate: number;
  timestamp: string;       // Format: "yyyy-MM-dd HH:mm:ss"
  source: string;
}
```

### CurrencyDto
```typescript
interface CurrencyDto {
  code: string;
  name: string;
  symbol: string;
  active: boolean;
}
```

### ExchangeRate
```typescript
interface ExchangeRate {
  id: number;
  baseCurrency: string;
  targetCurrency: string;
  rate: number;            // Up to 8 decimal places
  source: string;
  lastUpdated: string;     // ISO DateTime format
  createdAt: string;       // ISO DateTime format
  updatedAt: string;       // ISO DateTime format
}
```

### ConversionHistory
```typescript
interface ConversionHistory {
  id: number;
  fromCurrency: string;
  toCurrency: string;
  amount: number;
  convertedAmount: number;
  exchangeRate: number;
  ipAddress: string;
  userAgent: string;
  createdAt: string;       // ISO DateTime format
  updatedAt: string;       // ISO DateTime format
}
```

### ErrorResponseDto
```typescript
interface ErrorResponseDto {
  message: string;
  code?: string;
  path?: string;
  status: number;
  timestamp: string;       // Format: "yyyy-MM-dd HH:mm:ss"
}
```

---

## Error Handling

### HTTP Status Codes
- **200 OK**: Successful request
- **400 Bad Request**: Invalid request data or validation errors
- **404 Not Found**: Resource not found (currency, exchange rate, etc.)
- **500 Internal Server Error**: Server error

### Error Response Format
All error responses follow this format:
```json
{
  "message": "Detailed error message",
  "code": "ERROR_CODE",
  "path": "/api/v1/endpoint",
  "status": 400,
  "timestamp": "2025-08-02 14:30:45"
}
```

### Common Error Scenarios

#### Validation Errors (400)
```json
{
  "message": "From currency is required, Amount must be greater than 0",
  "status": 400,
  "timestamp": "2025-08-02 14:30:45",
  "path": "/api/v1/convert"
}
```

#### Currency Not Found (404)
```json
{
  "message": "Currency not found: XYZ",
  "code": "CURRENCY_NOT_FOUND",
  "status": 404,
  "timestamp": "2025-08-02 14:30:45",
  "path": "/api/v1/currencies/XYZ"
}
```

#### Exchange Rate Not Available (404)
```json
{
  "message": "Exchange rate not available for USD to XYZ",
  "code": "EXCHANGE_RATE_NOT_FOUND", 
  "status": 404,
  "timestamp": "2025-08-02 14:30:45",
  "path": "/api/v1/rates/USD/XYZ"
}
```

---

## Implementation Guidelines for UI

### 1. Form Validation
Implement client-side validation matching the API constraints:
- Currency codes: Exactly 3 characters, uppercase
- Amount: Minimum 0.01, maximum 15 digits with 4 decimal places
- Date formats: ISO date format (YYYY-MM-DD)

### 2. Error Handling
- Display user-friendly error messages based on the error response
- Handle network errors gracefully
- Implement retry logic for failed requests
- Show loading states during API calls

### 3. Data Formatting
- Display currency amounts with appropriate decimal places
- Format timestamps in user's local timezone
- Use currency symbols where appropriate
- Implement number formatting based on locale

### 4. Performance Considerations
- Cache currency list data (updates infrequently)
- Implement debouncing for real-time conversion
- Use pagination for historical data
- Consider implementing infinite scroll for large datasets

### 5. User Experience
- Provide autocomplete for currency selection
- Show exchange rate and timestamp information
- Implement currency swap functionality
- Display conversion history
- Add favorites/recent currencies

### 6. Example API Integration (JavaScript)

```javascript
// Convert currency
async function convertCurrency(baseCurrency, targetCurrency, amount) {
  try {
    const response = await fetch('/api/v1/convert', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        baseCurrency,
        targetCurrency,
        amount
      })
    });
    
    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message);
    }
    
    return await response.json();
  } catch (error) {
    console.error('Conversion failed:', error);
    throw error;
  }
}

// Get all currencies
async function getAllCurrencies() {
  try {
    const response = await fetch('/api/v1/currencies');
    if (!response.ok) {
      throw new Error('Failed to fetch currencies');
    }
    return await response.json();
  } catch (error) {
    console.error('Failed to fetch currencies:', error);
    throw error;
  }
}

// Get exchange rate
async function getExchangeRate(base, target) {
  try {
    const response = await fetch(`/api/v1/rates/${base}/${target}`);
    if (!response.ok) {
      const error = await response.json();
      throw new Error(error.message);
    }
    return await response.json();
  } catch (error) {
    console.error('Failed to fetch exchange rate:', error);
    throw error;
  }
}
```

---

## Testing Endpoints

You can test the API endpoints using curl commands:

```bash
# Convert currency
curl -X POST http://localhost:8080/api/v1/convert \
  -H "Content-Type: application/json" \
  -d '{"baseCurrency":"USD","targetCurrency":"EUR","amount":100}'

# Get all currencies
curl http://localhost:8080/api/v1/currencies

# Get specific currency
curl http://localhost:8080/api/v1/currencies/USD

# Get exchange rate
curl http://localhost:8080/api/v1/rates/USD/EUR

# Get conversion history
curl http://localhost:8080/api/v1/history?limit=10
```

---

## Notes
- All monetary amounts are handled as BigDecimal for precision
- Timestamps are in ISO format and should be converted to local time in UI
- The API tracks user IP and User-Agent for conversion history
- Exchange rates are cached and updated periodically from external sources
- Currency codes follow ISO 4217 standard
- The application uses PostgreSQL for data persistence and Redis for caching

This documentation provides everything needed to build a complete, stable UI for the Currency Converter API.
