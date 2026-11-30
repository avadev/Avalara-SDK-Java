/*
 * AvaTax Software Development Kit for Java (JRE)
 *
 * (c) 2004-2025 Avalara, Inc.
 *
 * For the full copyright and license information, please view the LICENSE
 * file that was distributed with this source code.
 *
 * Avalara Cross-Border Trade API
 *
 * The Avalara Cross-Border Trade API lets you build trade compliance into your own systems.  Nine cross-border trade compliance capabilities — classification, landed cost, restrictions, denied-party screening, country-of-origin / price / weight estimates, description enhancement, and tariff search — all under `/api/v1/trade/`.  ## Endpoint shapes  Each capability is exposed once, as **`POST {resource}`** (for example `POST /api/v1/trade/hs-classifications`). Every call is stateless compute: no resource is created, addressed, or retrievable. Errors are always RFC 9457 `application/problem+json`.  ## Authentication  Every request must be authenticated, for an account that has the Cross-Border Trade API enabled. Two mechanisms are supported:  - **License Key**, recommended for server-to-server integrations. Send your Account ID and a   License Key: `Authorization: Basic <Base64Encoded(AccountID:LicenseKey)>`. See `licenseKey`. - Bearer Token Authentication with an Avalara Identity access token:   `Authorization: Bearer <token>`. See `bearerAuth`.  All requests must be sent over HTTPS. Credentials are environment-specific: sandbox credentials do not work against production. Missing or invalid credentials return `401`; valid credentials for an account without access return `403`.  ### License Key  - A License Key is a secret generated for your Avalara account. Together with the Account   ID it identifies the account, not a person, so calls keep working when users change or   reset their passwords. - The Account ID is the 10-digit number of your Avalara account. It is shown in the   Avalara portal and in the welcome email for the account. - An account can have several named License Keys. Use a separate key per integration so   each can be replaced on its own. - A key created in sandbox (`https://sandbox.admin.avalara.com`) works only against the   sandbox server. A key created in production (`https://admin.avalara.com`) works only   against the production server.  ### How to obtain a License Key  1. Sign in to the Avalara portal for the target environment with a user that has the    **Account Admin** role. Users without it can view the list of keys but cannot create one. 2. Go to **Settings > License and API keys** and generate a new key with a descriptive name    (30 characters or fewer, for example `Trade API - checkout`). 3. Copy the key immediately. It is shown only once and cannot be retrieved later; if it is    lost, create a new key. 4. If key generation is not offered for your account, contact your Avalara account manager.  A user with the Account Admin role can also manage keys through the AvaTax REST v2 API, authenticating with username and password:  - List keys (names and dates only, never values): `GET /api/v2/accounts/{accountId}/licensekeys` - Create a named key: `POST /api/v2/accounts/{accountId}/licensekey` with body   `{\"name\": \"<key name>\"}`. The value is returned once in the response. Creating a key does   not revoke existing keys. - Delete a named key: `DELETE /api/v2/accounts/{accountId}/licensekey/{licenseKeyName}`   (URL-encode the name). - Do not call `POST /api/v2/accounts/{accountId}/resetlicensekey` unless you mean to replace   the account's default key. It invalidates that key for every integration that uses it.  The AvaTax REST hosts are `https://sandbox-rest.avatax.com` (sandbox) and `https://rest.avatax.com` (production).  ### Using and verifying the key  - Example: Account ID `1234567890` and License Key `myLicenseKey` give   `Authorization: Basic MTIzNDU2Nzg5MDpteUxpY2Vuc2VLZXk=`. - Check a key before calling the Trade API with `GET /api/v2/utilities/ping` on the AvaTax   REST host using the same header. A valid key returns `\"authenticated\": true` and   `\"authenticationType\": \"AccountIdLicenseKey\"`. - A wrong, deleted or malformed key returns `401`. - Store the License Key in a secrets manager. Never embed it in client-side code (browser or   mobile apps), commit it to source control, or write it to logs. If a key is exposed,   create a new key, switch your integration to it, then delete the exposed key.  ## Versioning  Two independent version numbers appear in this document and they are not the same thing.  - **`/api/v1/`** in the path is the *contract* version. It changes only on a breaking change,   and a new major version is served alongside the old one. - **`info.version`** is the *document* revision. It advances whenever this specification is   edited — including additive, non-breaking changes — so it moves far more often than `v1`,   but starts aligned with it (`1.0.0`) rather than carrying an unrelated release number.  There is no per-request version header or query parameter. A caller integrates against `/api/v1/`. `info.version` is editorial metadata and should not be referenced by client code.  ## Standard HTTP headers  OpenAPI forbids declaring `Accept`, `Content-Type`, and `Authorization` as `parameters` (they are expressed through `content`, `responses`, and `securitySchemes` instead), so their handling is documented here rather than repeated per operation. All of the following apply uniformly to every operation.  | Header | Direction | Handling | |---|---|---| | `Authorization` | request | Required on every operation. `Basic <Base64Encoded(AccountID:LicenseKey)>` (see `licenseKey`) or `Bearer <token>` (see `bearerAuth`). | | `Content-Type` | request | Required on `POST`. `application/json` is the only accepted request media type; anything else is rejected with `415`. | | `Accept` | request | Success is always `application/json`; errors are always `application/problem+json` regardless of `Accept`. An unsatisfiable `Accept` is rejected with `406`. | | `Accept-Encoding` | request | `gzip` and `deflate` are honoured; responses are otherwise uncompressed. | | `Accept-Language` | request | Accepted and ignored. Response text — including `message` and `title` — is English only. Country, region, and currency codes are locale-independent. | | `Accept-Charset` | request | Accepted and ignored. Responses are always UTF-8. | | `Date` | request | Accepted and ignored. Requests are not timestamp-validated; credential expiry is the only time-bound check. | | `X-Correlation-ID` | both | Optional on request, always present on response. See the parameter description. | | `X-Avalara-Client` | request | Optional caller identification for diagnostics. | | `Retry-After` | response | Present on `429` and `503`. | | `Prefer` | — | Not applicable. There is no asynchronous, partial, or minimal-return mode to select; every call is synchronous and returns its full result. | | `If-Match`, `If-None-Match`, `If-Range` | — | Not applicable. Nothing is stored, so there is no entity to version; no `ETag` or `Last-Modified` is issued and conditional requests would have nothing to compare against. |  ## Stateless  Every endpoint is stateless. No request or result is persisted, nothing is retrievable afterwards, and there are no resource identifiers. A response is the complete and only record of a call.  Consequently **no `POST` returns a `Location` header**, and none ever will. A `Location` header presupposes a created resource with a URI that can be fetched later; there is no such URI here. This is a deliberate, documented departure from the usual expectation that `POST` returns `201` plus `Location` — these operations compute, they do not create, which is also why their operation ids are not `create…`.  Callers who need an audit trail — classification rationale for a customs entry, evidence of denied-party due diligence, the basis of a duty figure — must store the request and response themselves, together with the time of the call. Nothing can be reconstructed from this API after the fact.  ## Legal scope  Results are informational. They are not a customs ruling, a compliance determination, or legal advice. The importer of record remains responsible for the accuracy of every declaration.  `coo-predictions`, `price-predictions`, and `weight-predictions` return statistical outputs, each labelled with a `basis` field, and must not supply declared values on a customs entry. Customs value must be the transaction value actually paid — not a market estimate. Origin must be substantiated by supplier documentation — not a statistical prior. A predicted weight must be replaced by a measurement before filing. 
 *
 * @author     Sachin Baijal <sachin.baijal@avalara.com>
 * @author     Jonathan Wenger <jonathan.wenger@avalara.com>
 * @copyright  2004-2025 Avalara, Inc.
 * @license    https://www.apache.org/licenses/LICENSE-2.0
 * @link       https://github.com/avadev/Avalara-SDK-Java
 */

package Avalara.SDK.api.CrossBorder.V1;

import Avalara.SDK.ApiCallback;
import Avalara.SDK.ApiClient;
import Avalara.SDK.ApiException;
import Avalara.SDK.ApiResponse;
import Avalara.SDK.Configuration;
import Avalara.SDK.Pair;
import Avalara.SDK.ProgressRequestBody;
import Avalara.SDK.ProgressResponseBody;
import Avalara.SDK.AvalaraMicroservice;


import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.util.*;


import Avalara.SDK.model.CrossBorder.V1.CalculationRequest;
import Avalara.SDK.model.CrossBorder.V1.CalculationResponse;
import Avalara.SDK.model.CrossBorder.V1.Problem;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DutiesAndTaxesApi {
    private ApiClient localVarApiClient;
    private int localHostIndex;
    private String localCustomBaseUrl;

    public DutiesAndTaxesApi(ApiClient apiClient) {
        this.localVarApiClient = apiClient;
        SetConfiguration(apiClient);
    }

    public ApiClient getApiClient() {
        return localVarApiClient;
    }

    public int getHostIndex() {
        return localHostIndex;
    }

    public void setHostIndex(int hostIndex) {
        this.localHostIndex = hostIndex;
    }

    public String getCustomBaseUrl() {
        return localCustomBaseUrl;
    }

    public void setCustomBaseUrl(String customBaseUrl) {
        this.localCustomBaseUrl = customBaseUrl;
    }

    /**
     * Build call for calculateLandedCost
     * @param requestOptions Object which represents the options available for a given API/request
     * @param _callback Callback for upload/download progress
     * @return Call to execute
     * @throws ApiException If fail to serialize the request body object
     * @http.response.details
     <table summary="Response Details" border="1">
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> Success. </td><td>  * X-Correlation-ID -  <br>  </td></tr>
        <tr><td> 400 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 401 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 403 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 405 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 406 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 415 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 422 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 429 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 500 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 503 </td><td>  </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call calculateLandedCostCall(CalculateLandedCostRequest requestParameters, final ApiCallback _callback) throws ApiException {
        String basePath = null;

        // Operation Servers
        String[] localBasePaths = new String[] {  };

        //OAuth2 Scopes
        String requiredScopes = "";

        // Determine Base Path to Use
        if (localCustomBaseUrl != null){
            basePath = localCustomBaseUrl;
        } else if ( localBasePaths.length > 0 ) {
            basePath = localBasePaths[localHostIndex];
        } else {
            basePath = null;
        }

        Object localVarPostBody = requestParameters.getCalculationRequest();

        // create path and map variables
        String localVarPath = "/api/v1/trade/calculations";

        List<Pair> localVarQueryParams = new ArrayList<Pair>();
        List<Pair> localVarCollectionQueryParams = new ArrayList<Pair>();
        Map<String, String> localVarHeaderParams = new HashMap<String, String>();
        Map<String, String> localVarCookieParams = new HashMap<String, String>();
        Map<String, Object> localVarFormParams = new HashMap<String, Object>();

        if (requestParameters.getXCorrelationID() != null) {
            localVarHeaderParams.put("X-Correlation-ID", localVarApiClient.parameterToString(requestParameters.getXCorrelationID()));
        }

        if (requestParameters.getXAvalaraClient() != null) {
            localVarHeaderParams.put("X-Avalara-Client", localVarApiClient.parameterToString(requestParameters.getXAvalaraClient()));
        }

        final String[] localVarAccepts = {
            "application/json", "application/problem+json"
        };
        final String localVarAccept = localVarApiClient.selectHeaderAccept(localVarAccepts);
        if (localVarAccept != null && !localVarHeaderParams.containsKey("Accept")) {
            localVarHeaderParams.put("Accept", localVarAccept);
        }

        final String[] localVarContentTypes = {
            "application/json"
        };
        final String localVarContentType = localVarApiClient.selectHeaderContentType(localVarContentTypes);
        if (localVarContentType != null) {
            localVarHeaderParams.put("Content-Type", localVarContentType);
        }
        String[] localVarAuthNames = new String[] { "OAuth", "licenseKey", "bearerAuth" };
        return localVarApiClient.buildCall(basePath, localVarPath, "POST", localVarQueryParams, localVarCollectionQueryParams, localVarPostBody, localVarHeaderParams, localVarCookieParams, localVarFormParams, localVarAuthNames, _callback, requiredScopes, AvalaraMicroservice.CrossBorder);
    }

    @SuppressWarnings("rawtypes")
    private okhttp3.Call calculateLandedCostValidateBeforeCall(CalculateLandedCostRequest requestParameters, final ApiCallback _callback) throws ApiException {
        
        // verify the required parameter 'requestParameters.calculationRequest' is set
        if (requestParameters.getCalculationRequest() == null) {
            throw new ApiException("Missing the required parameter 'requestParameters.calculationRequest' when calling calculateLandedCost(Async)");
        }
        

        okhttp3.Call localVarCall = calculateLandedCostCall(requestParameters, _callback);
        return localVarCall;

    }

    /**
     * Calculate duty, tax, and fees
     * Calculates the import duty, tax, and fees for a shipment, so you can show or collect the landed cost before the goods ship. Charges are returned per line and, for charges assessed once per shipment, at the shipment level.  **Note:** &#x60;countryOfOrigin&#x60; (COO) is optional on each item, but for the most accurate tariff calculation, provide it. The duty rate, preferential (FTA) eligibility, and antidumping exposure are all resolved against it; a line without it is priced with none of those origin-specific rates.  ## Gifts  Set &#x60;natureType&#x60; to &#x60;31&#x60; when the shipment is a gift: goods sent without payment. The destination&#39;s gift relief then decides the result, from the shipment&#39;s total goods value (&#x60;unitValue × quantity&#x60; over all items; shipping, handling, and insurance excluded) and each line&#39;s HS code.  | Gift | Result | |---|---| | Within the destination&#39;s gift limit | Duty and tax components are returned with &#x60;amount&#x60; &#x60;0.00&#x60;. Fees are still charged. | | Above the limit | Depends on the destination: duty relieved on some items, duty waived but tax charged, only the value above the limit charged, or the standard calculation. | | Contains goods the destination excludes from gift relief, such as alcohol or tobacco | No relief: the standard calculation. | | Destination without gift relief | The standard calculation. |  &#x60;additionalInfo&#x60; in the response gives the reason as a code, a colon, and a sentence, for example &#x60;GIFT_EXEMPT_US: No duties or taxes calculated because the gift is within the US limit of 100 USD.&#x60; Read the code; the sentence is display text.  A gift to &#x60;US&#x60; is quoted duty only, with no state sales tax; &#x60;destinationRegion&#x60; is still required. Any other &#x60;natureType&#x60;, or none, gives the standard calculation and no &#x60;additionalInfo&#x60;. Declare a shipment the recipient paid for as a sale (for example &#x60;11&#x60;), never as a gift. 
     * @param requestOptions Object which represents the options available for a given API/request
     * @return CalculationResponse
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table summary="Response Details" border="1">
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> Success. </td><td>  * X-Correlation-ID -  <br>  </td></tr>
        <tr><td> 400 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 401 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 403 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 405 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 406 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 415 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 422 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 429 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 500 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 503 </td><td>  </td><td>  -  </td></tr>
     </table>
     */
    public CalculationResponse calculateLandedCost(CalculateLandedCostRequest requestParameters) throws ApiException {
        ApiResponse<CalculationResponse> localVarResp = calculateLandedCostWithHttpInfo(requestParameters);
        return localVarResp.getData();
    }

    /**
     * Calculate duty, tax, and fees
     * Calculates the import duty, tax, and fees for a shipment, so you can show or collect the landed cost before the goods ship. Charges are returned per line and, for charges assessed once per shipment, at the shipment level.  **Note:** &#x60;countryOfOrigin&#x60; (COO) is optional on each item, but for the most accurate tariff calculation, provide it. The duty rate, preferential (FTA) eligibility, and antidumping exposure are all resolved against it; a line without it is priced with none of those origin-specific rates.  ## Gifts  Set &#x60;natureType&#x60; to &#x60;31&#x60; when the shipment is a gift: goods sent without payment. The destination&#39;s gift relief then decides the result, from the shipment&#39;s total goods value (&#x60;unitValue × quantity&#x60; over all items; shipping, handling, and insurance excluded) and each line&#39;s HS code.  | Gift | Result | |---|---| | Within the destination&#39;s gift limit | Duty and tax components are returned with &#x60;amount&#x60; &#x60;0.00&#x60;. Fees are still charged. | | Above the limit | Depends on the destination: duty relieved on some items, duty waived but tax charged, only the value above the limit charged, or the standard calculation. | | Contains goods the destination excludes from gift relief, such as alcohol or tobacco | No relief: the standard calculation. | | Destination without gift relief | The standard calculation. |  &#x60;additionalInfo&#x60; in the response gives the reason as a code, a colon, and a sentence, for example &#x60;GIFT_EXEMPT_US: No duties or taxes calculated because the gift is within the US limit of 100 USD.&#x60; Read the code; the sentence is display text.  A gift to &#x60;US&#x60; is quoted duty only, with no state sales tax; &#x60;destinationRegion&#x60; is still required. Any other &#x60;natureType&#x60;, or none, gives the standard calculation and no &#x60;additionalInfo&#x60;. Declare a shipment the recipient paid for as a sale (for example &#x60;11&#x60;), never as a gift. 
     * @param requestOptions Object which represents the options available for a given API/request
     * @return ApiResponse&lt;CalculationResponse&gt;
     * @throws ApiException If fail to call the API, e.g. server error or cannot deserialize the response body
     * @http.response.details
     <table summary="Response Details" border="1">
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> Success. </td><td>  * X-Correlation-ID -  <br>  </td></tr>
        <tr><td> 400 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 401 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 403 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 405 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 406 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 415 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 422 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 429 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 500 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 503 </td><td>  </td><td>  -  </td></tr>
     </table>
     */
    public ApiResponse<CalculationResponse> calculateLandedCostWithHttpInfo(CalculateLandedCostRequest requestParameters) throws ApiException {
        okhttp3.Call localVarCall = calculateLandedCostValidateBeforeCall(requestParameters, null);
        Type localVarReturnType = new TypeToken<CalculationResponse>(){}.getType();
        return localVarApiClient.execute(localVarCall, localVarReturnType);
    }

    /**
     * Calculate duty, tax, and fees (asynchronously)
     * Calculates the import duty, tax, and fees for a shipment, so you can show or collect the landed cost before the goods ship. Charges are returned per line and, for charges assessed once per shipment, at the shipment level.  **Note:** &#x60;countryOfOrigin&#x60; (COO) is optional on each item, but for the most accurate tariff calculation, provide it. The duty rate, preferential (FTA) eligibility, and antidumping exposure are all resolved against it; a line without it is priced with none of those origin-specific rates.  ## Gifts  Set &#x60;natureType&#x60; to &#x60;31&#x60; when the shipment is a gift: goods sent without payment. The destination&#39;s gift relief then decides the result, from the shipment&#39;s total goods value (&#x60;unitValue × quantity&#x60; over all items; shipping, handling, and insurance excluded) and each line&#39;s HS code.  | Gift | Result | |---|---| | Within the destination&#39;s gift limit | Duty and tax components are returned with &#x60;amount&#x60; &#x60;0.00&#x60;. Fees are still charged. | | Above the limit | Depends on the destination: duty relieved on some items, duty waived but tax charged, only the value above the limit charged, or the standard calculation. | | Contains goods the destination excludes from gift relief, such as alcohol or tobacco | No relief: the standard calculation. | | Destination without gift relief | The standard calculation. |  &#x60;additionalInfo&#x60; in the response gives the reason as a code, a colon, and a sentence, for example &#x60;GIFT_EXEMPT_US: No duties or taxes calculated because the gift is within the US limit of 100 USD.&#x60; Read the code; the sentence is display text.  A gift to &#x60;US&#x60; is quoted duty only, with no state sales tax; &#x60;destinationRegion&#x60; is still required. Any other &#x60;natureType&#x60;, or none, gives the standard calculation and no &#x60;additionalInfo&#x60;. Declare a shipment the recipient paid for as a sale (for example &#x60;11&#x60;), never as a gift. 
     * @param requestOptions Object which represents the options available for a given API/request
     * @param _callback The callback to be executed when the API call finishes
     * @return The request call
     * @throws ApiException If fail to process the API call, e.g. serializing the request body object
     * @http.response.details
     <table summary="Response Details" border="1">
        <tr><td> Status Code </td><td> Description </td><td> Response Headers </td></tr>
        <tr><td> 200 </td><td> Success. </td><td>  * X-Correlation-ID -  <br>  </td></tr>
        <tr><td> 400 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 401 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 403 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 405 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 406 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 415 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 422 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 429 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 500 </td><td>  </td><td>  -  </td></tr>
        <tr><td> 503 </td><td>  </td><td>  -  </td></tr>
     </table>
     */
    public okhttp3.Call calculateLandedCostAsync(CalculateLandedCostRequest requestParameters, final ApiCallback<CalculationResponse> _callback) throws ApiException {

        okhttp3.Call localVarCall = calculateLandedCostValidateBeforeCall(requestParameters, _callback);
        Type localVarReturnType = new TypeToken<CalculationResponse>(){}.getType();
        localVarApiClient.executeAsync(localVarCall, localVarReturnType, _callback);
        return localVarCall;
    }
    /**
    * Represents the Request object for the CalculateLandedCost API
    *
    * @param calculationRequest </param>
    * @param xCorrelationID Optional client-supplied identifier used to trace a single logical operation across systems.  When supplied, the value is propagated unchanged to every Avalara service involved in servicing the call and returned unchanged in the `X-Correlation-ID` response header. When omitted, the server generates one and propagates that instead — so a correlation id is always present and always returned.  Opaque to the server: it does not affect routing, caching, or the computed result, and it carries no idempotency guarantee. Reusing a value across unrelated calls is permitted but makes tracing ambiguous. A UUID is recommended.  (optional)</param>
    * @param xAvalaraClient Optional caller identification, used for support diagnostics and usage analytics.  Convention is `AppName; AppVersion; Adapter; AdapterVersion; MachineName` — any component may be omitted. Purely informational: it does not affect authentication, routing, or the computed result.  (optional)</param>
    */
    public class CalculateLandedCostRequest {
        private CalculationRequest calculationRequest;
        private String xCorrelationID;
        private String xAvalaraClient;

        public CalculateLandedCostRequest () {
        }

        public CalculationRequest getCalculationRequest() { return calculationRequest; }
        public void setCalculationRequest(CalculationRequest calculationRequest) { this.calculationRequest = calculationRequest; }
        public String getXCorrelationID() { return xCorrelationID; }
        public void setXCorrelationID(String xCorrelationID) { this.xCorrelationID = xCorrelationID; }
        public String getXAvalaraClient() { return xAvalaraClient; }
        public void setXAvalaraClient(String xAvalaraClient) { this.xAvalaraClient = xAvalaraClient; }
    }

    /**
    * Getter function to instantiate Request class
    * @returns CalculateLandedCostRequest
    */
    public CalculateLandedCostRequest getCalculateLandedCostRequest() {
        return this.new CalculateLandedCostRequest();
    }

    private void SetConfiguration(ApiClient client) {
        if (client == null) throw new MissingFormatArgumentException("client");
        this.localVarApiClient.setSdkVersion("26.11.0");
    }
}

