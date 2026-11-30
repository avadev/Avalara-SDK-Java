# DutiesAndTaxesApi

All URIs are relative to *https://trade.api.sbx.avalara.com*

Method | HTTP request | Description
------------- | ------------- | -------------
[**calculateLandedCost**](DutiesAndTaxesApi.md#calculateLandedCost) | **POST** /api/v1/trade/calculations | Calculate duty, tax, and fees



## calculateLandedCost

> CalculationResponse calculateLandedCost(calculationRequest, xCorrelationID, xAvalaraClient)

Calculate duty, tax, and fees

Calculates the import duty, tax, and fees for a shipment, so you can show or collect the landed cost before the goods ship. Charges are returned per line and, for charges assessed once per shipment, at the shipment level.  **Note:** &#x60;countryOfOrigin&#x60; (COO) is optional on each item, but for the most accurate tariff calculation, provide it. The duty rate, preferential (FTA) eligibility, and antidumping exposure are all resolved against it; a line without it is priced with none of those origin-specific rates.  ## Gifts  Set &#x60;natureType&#x60; to &#x60;31&#x60; when the shipment is a gift: goods sent without payment. The destination&#39;s gift relief then decides the result, from the shipment&#39;s total goods value (&#x60;unitValue × quantity&#x60; over all items; shipping, handling, and insurance excluded) and each line&#39;s HS code.  | Gift | Result | |---|---| | Within the destination&#39;s gift limit | Duty and tax components are returned with &#x60;amount&#x60; &#x60;0.00&#x60;. Fees are still charged. | | Above the limit | Depends on the destination: duty relieved on some items, duty waived but tax charged, only the value above the limit charged, or the standard calculation. | | Contains goods the destination excludes from gift relief, such as alcohol or tobacco | No relief: the standard calculation. | | Destination without gift relief | The standard calculation. |  &#x60;additionalInfo&#x60; in the response gives the reason as a code, a colon, and a sentence, for example &#x60;GIFT_EXEMPT_US: No duties or taxes calculated because the gift is within the US limit of 100 USD.&#x60; Read the code; the sentence is display text.  A gift to &#x60;US&#x60; is quoted duty only, with no state sales tax; &#x60;destinationRegion&#x60; is still required. Any other &#x60;natureType&#x60;, or none, gives the standard calculation and no &#x60;additionalInfo&#x60;. Declare a shipment the recipient paid for as a sale (for example &#x60;11&#x60;), never as a gift. 

### Example

```java
// Import classes:
import Avalara.SDK.ApiClient;
import Avalara.SDK.ApiException;
import Avalara.SDK.Configuration;
import Avalara.SDK.auth.*;
import Avalara.SDK.models.*;
import Avalara.SDK.api.CrossBorder.V1.DutiesAndTaxesApi;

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

        DutiesAndTaxesApi apiInstance = new DutiesAndTaxesApi(apiClient);
        CalculationRequest calculationRequest = new CalculationRequest(); // CalculationRequest | 
        String xCorrelationID = "6b1f2e40-9c3a-4d55-8a21-0f7c9b2d1e88"; // String | Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the `X-Correlation-ID` response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended. 
        String xAvalaraClient = "AcmeCommerce; 3.2.0; AvalaraNetClient; 24.1.0; ACME-WEB-01"; // String | Optional caller identification, used for support diagnostics and usage analytics.  Convention is `AppName; AppVersion; Adapter; AdapterVersion; MachineName` — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result. 
        try {
            CalculationResponse result = apiInstance.calculateLandedCost(calculationRequest, xCorrelationID, xAvalaraClient);
            System.out.println(result);
        } catch (ApiException e) {
            System.err.println("Exception when calling DutiesAndTaxesApi#calculateLandedCost");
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
 **calculationRequest** | [**CalculationRequest**](CalculationRequest.md)|  |
 **xCorrelationID** | **String**| Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the &#x60;X-Correlation-ID&#x60; response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended.  | [optional]
 **xAvalaraClient** | **String**| Optional caller identification, used for support diagnostics and usage analytics.  Convention is &#x60;AppName; AppVersion; Adapter; AdapterVersion; MachineName&#x60; — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result.  | [optional]

### Return type

[**CalculationResponse**](CalculationResponse.md)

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

