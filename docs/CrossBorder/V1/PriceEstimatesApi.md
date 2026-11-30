# PriceEstimatesApi

All URIs are relative to *https://trade.api.sbx.avalara.com*

Method | HTTP request | Description
------------- | ------------- | -------------
[**predictPrice**](PriceEstimatesApi.md#predictPrice) | **POST** /api/v1/trade/price-predictions | Estimate a market price range for a product



## predictPrice

> PricePredictionResponse predictPrice(pricePredictionRequest, xCorrelationID, xAvalaraClient)

Estimate a market price range for a product

Estimates a typical market price range for a product from its description. This is a market estimate, not a transaction value: never use it as a declared value.  The predictor estimates in its own currency (US dollars today), and the figures are converted to the &#x60;currency&#x60; you request at the current exchange rate, so &#x60;priceRange&#x60; is in that currency. A request in the predictor&#39;s own currency, &#x60;USD&#x60; by default, needs no conversion. If the exchange rate cannot be obtained the request fails with &#x60;503 sourceUnavailable&#x60;; the response never carries figures in one currency under another currency&#39;s label. 

### Example

```java
// Import classes:
import Avalara.SDK.ApiClient;
import Avalara.SDK.ApiException;
import Avalara.SDK.Configuration;
import Avalara.SDK.auth.*;
import Avalara.SDK.models.*;
import Avalara.SDK.api.CrossBorder.V1.PriceEstimatesApi;

public class Example {
    public static void main(String[] args) {
        Configuration configuration = new Configuration();
        configuration.setAppName("Test");
        configuration.setAppVersion("1.0");
        configuration.setMachineName("LocalBox");
        configuration.setTimeout(5000);
        configuration.setEnvironment(AvaTaxEnvironment.Sandbox);
        // Configure HTTP basic authorization
        configuration.setUsername("YOUR USERNAME");
        configuration.setPassword("YOUR PASSWORD");
        // Configure OAuth2 access token for authorization
        configuration.setBearerToken("YOUR ACCESS TOKEN");
        
        ApiClient apiClient = new ApiClient(configuration);

        PriceEstimatesApi apiInstance = new PriceEstimatesApi(apiClient);
        PricePredictionRequest pricePredictionRequest = new PricePredictionRequest(); // PricePredictionRequest | 
        String xCorrelationID = "6b1f2e40-9c3a-4d55-8a21-0f7c9b2d1e88"; // String | Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the `X-Correlation-ID` response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended. 
        String xAvalaraClient = "AcmeCommerce; 3.2.0; AvalaraNetClient; 24.1.0; ACME-WEB-01"; // String | Optional caller identification, used for support diagnostics and usage analytics.  Convention is `AppName; AppVersion; Adapter; AdapterVersion; MachineName` — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result. 
        try {
            PricePredictionResponse result = apiInstance.predictPrice(pricePredictionRequest, xCorrelationID, xAvalaraClient);
            System.out.println(result);
        } catch (ApiException e) {
            System.err.println("Exception when calling PriceEstimatesApi#predictPrice");
            System.err.println("Status code: " + e.getCode());
            System.err.println("Reason: " + e.getResponseBody());
            System.err.println("Response headers: " + e.getResponseHeaders());
            e.printStackTrace();
        }
    }
}
```

### Parameters


Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **pricePredictionRequest** | [**PricePredictionRequest**](PricePredictionRequest.md)|  |
 **xCorrelationID** | **String**| Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the &#x60;X-Correlation-ID&#x60; response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended.  | [optional]
 **xAvalaraClient** | **String**| Optional caller identification, used for support diagnostics and usage analytics.  Convention is &#x60;AppName; AppVersion; Adapter; AdapterVersion; MachineName&#x60; — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result.  | [optional]

### Return type

[**PricePredictionResponse**](PricePredictionResponse.md)

### Authorization

[licenseKey](../README.md#licenseKey), [bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json, application/problem+json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Success. |  * X-Correlation-ID -  <br>  |
| **400** |  |  -  |
| **401** |  |  -  |
| **403** |  |  -  |
| **405** |  |  -  |
| **406** |  |  -  |
| **415** |  |  -  |
| **422** |  |  -  |
| **429** |  |  -  |
| **500** |  |  -  |
| **503** |  |  -  |

