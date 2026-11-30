# HsClassificationApi

All URIs are relative to *https://trade.api.sbx.avalara.com*

Method | HTTP request | Description
------------- | ------------- | -------------
[**classifyProduct**](HsClassificationApi.md#classifyProduct) | **POST** /api/v1/trade/hs-classifications | Classify a product description to an HS code



## classifyProduct

> ClassificationResponse classifyProduct(classificationRequest, xCorrelationID, xAvalaraClient)

Classify a product description to an HS code

Returns the most likely tariff code for a product description, in the destination country&#39;s own tariff system. 

### Example

```java
// Import classes:
import Avalara.SDK.ApiClient;
import Avalara.SDK.ApiException;
import Avalara.SDK.Configuration;
import Avalara.SDK.auth.*;
import Avalara.SDK.models.*;
import Avalara.SDK.api.CrossBorder.V1.HsClassificationApi;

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

        HsClassificationApi apiInstance = new HsClassificationApi(apiClient);
        ClassificationRequest classificationRequest = new ClassificationRequest(); // ClassificationRequest | 
        String xCorrelationID = "6b1f2e40-9c3a-4d55-8a21-0f7c9b2d1e88"; // String | Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the `X-Correlation-ID` response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended. 
        String xAvalaraClient = "AcmeCommerce; 3.2.0; AvalaraNetClient; 24.1.0; ACME-WEB-01"; // String | Optional caller identification, used for support diagnostics and usage analytics.  Convention is `AppName; AppVersion; Adapter; AdapterVersion; MachineName` — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result. 
        try {
            ClassificationResponse result = apiInstance.classifyProduct(classificationRequest, xCorrelationID, xAvalaraClient);
            System.out.println(result);
        } catch (ApiException e) {
            System.err.println("Exception when calling HsClassificationApi#classifyProduct");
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
 **classificationRequest** | [**ClassificationRequest**](ClassificationRequest.md)|  |
 **xCorrelationID** | **String**| Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the &#x60;X-Correlation-ID&#x60; response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended.  | [optional]
 **xAvalaraClient** | **String**| Optional caller identification, used for support diagnostics and usage analytics.  Convention is &#x60;AppName; AppVersion; Adapter; AdapterVersion; MachineName&#x60; — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result.  | [optional]

### Return type

[**ClassificationResponse**](ClassificationResponse.md)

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

