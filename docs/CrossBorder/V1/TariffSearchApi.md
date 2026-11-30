# TariffSearchApi

All URIs are relative to *https://trade.api.sbx.avalara.com*

Method | HTTP request | Description
------------- | ------------- | -------------
[**searchTariffs**](TariffSearchApi.md#searchTariffs) | **POST** /api/v1/trade/tariff-search | Get a product&#39;s duty rates, restrictions and trade-remedy orders by effective date



## searchTariffs

> List&lt;TariffSnapshot&gt; searchTariffs(tariffSearchRequest, xCorrelationID, xAvalaraClient)

Get a product&#39;s duty rates, restrictions and trade-remedy orders by effective date

**Returns dated tariff snapshots for one product: duty rates, restrictions and trade-remedy orders, dated across a window.** It is not a landed-cost calculation, since no value or quantity is involved. Use &#x60;POST /calculations&#x60; for amounts.  Given a lane and a tariff code, each snapshot gives the MFN rate, any punitive duties (IEEPA, Section 122, Section 232, Section 301) with the exemptions evaluated against your claims, preferential (FTA) rates, countervailing and anti-dumping duty orders, and import restrictions including PGA requirements. &#x60;effectiveRate&#x60; gives the total as one fraction where a single fraction describes it; otherwise &#x60;effectiveRateFormula&#x60; states it.  Send &#x60;startDate&#x60; and &#x60;endDate&#x60; to see how the duty changes over a window. The response is in date order: the first snapshot is the one in effect on &#x60;startDate&#x60;, followed by one for each later date in the window on which the tariff engine reports a change. It is not one snapshot per day, so a window with no change returns a single snapshot. Without &#x60;startDate&#x60; the window starts today; without &#x60;endDate&#x60; it runs through today. Omit both for a single snapshot at today&#39;s rates. The response is always an array, even when it holds one snapshot.  Every input rule is checked by the tariff engine, and &#x60;detail&#x60; always states the rule that was broken:  - &#x60;400 invalidRequest&#x60; for a malformed request: a missing required field, a value that is too   long or in the wrong format (including a date that is not &#x60;YYYY-MM-DD&#x60;), an &#x60;endDate&#x60;   before &#x60;startDate&#x60;, an unknown &#x60;shipmentType&#x60;, or a &#x60;section232Parameters&#x60; that is not an   object. - &#x60;422 unknownCountry&#x60; for a country code that is not recognised. - &#x60;422 unknownHsCode&#x60; for an &#x60;hsCode&#x60; that is not in the destination&#39;s schedule. - &#x60;422 unsupportedRoute&#x60; for a well-formed request the lane cannot answer: &#x60;postal&#x60; outside   the US, or an &#x60;ftaName&#x60; that matches none of the product&#39;s FTA rates.  Requires tariff search access on the caller&#39;s account, which is separate from access to &#x60;POST /calculations&#x60;. Without it, the call is &#x60;403 forbidden&#x60;.  Stateless compute: nothing is created or persisted and there is no resource URI, so the response carries **no &#x60;Location&#x60; header**. See *Stateless* in the introduction. 

### Example

```java
// Import classes:
import Avalara.SDK.ApiClient;
import Avalara.SDK.ApiException;
import Avalara.SDK.Configuration;
import Avalara.SDK.auth.*;
import Avalara.SDK.models.*;
import Avalara.SDK.api.CrossBorder.V1.TariffSearchApi;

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

        TariffSearchApi apiInstance = new TariffSearchApi(apiClient);
        TariffSearchRequest tariffSearchRequest = new TariffSearchRequest(); // TariffSearchRequest | 
        String xCorrelationID = "6b1f2e40-9c3a-4d55-8a21-0f7c9b2d1e88"; // String | Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the `X-Correlation-ID` response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended. 
        String xAvalaraClient = "AcmeCommerce; 3.2.0; AvalaraNetClient; 24.1.0; ACME-WEB-01"; // String | Optional caller identification, used for support diagnostics and usage analytics.  Convention is `AppName; AppVersion; Adapter; AdapterVersion; MachineName` — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result. 
        try {
            List<TariffSnapshot> result = apiInstance.searchTariffs(tariffSearchRequest, xCorrelationID, xAvalaraClient);
            System.out.println(result);
        } catch (ApiException e) {
            System.err.println("Exception when calling TariffSearchApi#searchTariffs");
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
 **tariffSearchRequest** | [**TariffSearchRequest**](TariffSearchRequest.md)|  |
 **xCorrelationID** | **String**| Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the &#x60;X-Correlation-ID&#x60; response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended.  | [optional]
 **xAvalaraClient** | **String**| Optional caller identification, used for support diagnostics and usage analytics.  Convention is &#x60;AppName; AppVersion; Adapter; AdapterVersion; MachineName&#x60; — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result.  | [optional]

### Return type

[**List&lt;TariffSnapshot&gt;**](TariffSnapshot.md)

### Authorization

[licenseKey](../README.md#licenseKey), [bearerAuth](../README.md#bearerAuth)

### HTTP request headers

- **Content-Type**: application/json
- **Accept**: application/json, application/problem+json


### HTTP response details
| Status code | Description | Response headers |
|-------------|-------------|------------------|
| **200** | Dated snapshots in date order, starting at the window&#39;s first date. |  * X-Correlation-ID -  <br>  |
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

