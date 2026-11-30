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

package Avalara.SDK.model.CrossBorder.V1;

import java.util.Objects;
import Avalara.SDK.model.CrossBorder.V1.TariffSearchExemption;
import Avalara.SDK.model.CrossBorder.V1.TariffSearchSection232Parameters;
import com.google.gson.TypeAdapter;
import com.google.gson.annotations.JsonAdapter;
import com.google.gson.annotations.SerializedName;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import Avalara.SDK.JSON;

/**
 * One product&#39;s lane and tariff code. Every rule on these fields is applied by the compliance engine, not by schema validation here: a malformed request is a &#x60;400 invalidRequest&#x60;, an unknown country or HS code a &#x60;422 unknownCountry&#x60; / &#x60;unknownHsCode&#x60;, and a lane rule (&#x60;postal&#x60; outside the US, an unmatched &#x60;ftaName&#x60;) a &#x60;422 unsupportedRoute&#x60;. &#x60;detail&#x60; names the rule. 
 */
@javax.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.7.0")
public class TariffSearchRequest {
  public static final String SERIALIZED_NAME_SHIP_FROM = "shipFrom";
  @SerializedName(SERIALIZED_NAME_SHIP_FROM)
  private String shipFrom;

  public static final String SERIALIZED_NAME_DESTINATION_COUNTRY = "destinationCountry";
  @SerializedName(SERIALIZED_NAME_DESTINATION_COUNTRY)
  private String destinationCountry;

  public static final String SERIALIZED_NAME_COUNTRY_OF_ORIGIN = "countryOfOrigin";
  @SerializedName(SERIALIZED_NAME_COUNTRY_OF_ORIGIN)
  private String countryOfOrigin;

  public static final String SERIALIZED_NAME_HS_CODE = "hsCode";
  @SerializedName(SERIALIZED_NAME_HS_CODE)
  private String hsCode;

  public static final String SERIALIZED_NAME_TITLE = "title";
  @SerializedName(SERIALIZED_NAME_TITLE)
  private String title;

  public static final String SERIALIZED_NAME_MANUFACTURER_NAME = "manufacturerName";
  @SerializedName(SERIALIZED_NAME_MANUFACTURER_NAME)
  private String manufacturerName;

  /**
   * Optional, with no default. &#x60;postal&#x60; (US imports only) applies US inbound postal duty treatment: punitive duties only, no CVD/ADD or FTA. &#x60;courier&#x60;, or omitting the field, applies standard duty treatment. 
   */
  @JsonAdapter(ShipmentTypeEnum.Adapter.class)
  public enum ShipmentTypeEnum {
    POSTAL("postal"),
    
    COURIER("courier");

    private String value;

    ShipmentTypeEnum(String value) {
      this.value = value;
    }

    public String getValue() {
      return value;
    }

    @Override
    public String toString() {
      return String.valueOf(value);
    }

    public static ShipmentTypeEnum fromValue(String value) {
      for (ShipmentTypeEnum b : ShipmentTypeEnum.values()) {
        if (b.value.equals(value)) {
          return b;
        }
      }
      throw new IllegalArgumentException("Unexpected value '" + value + "'");
    }

    public static class Adapter extends TypeAdapter<ShipmentTypeEnum> {
      @Override
      public void write(final JsonWriter jsonWriter, final ShipmentTypeEnum enumeration) throws IOException {
        jsonWriter.value(enumeration.getValue());
      }

      @Override
      public ShipmentTypeEnum read(final JsonReader jsonReader) throws IOException {
        String value =  jsonReader.nextString();
        return ShipmentTypeEnum.fromValue(value);
      }
    }

    public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      String value = jsonElement.getAsString();
      ShipmentTypeEnum.fromValue(value);
    }
  }

  public static final String SERIALIZED_NAME_SHIPMENT_TYPE = "shipmentType";
  @SerializedName(SERIALIZED_NAME_SHIPMENT_TYPE)
  private ShipmentTypeEnum shipmentType;

  public static final String SERIALIZED_NAME_PREFERENCE_PROGRAM_APPLICABLE = "preferenceProgramApplicable";
  @SerializedName(SERIALIZED_NAME_PREFERENCE_PROGRAM_APPLICABLE)
  private Boolean preferenceProgramApplicable;

  public static final String SERIALIZED_NAME_FTA_NAME = "ftaName";
  @SerializedName(SERIALIZED_NAME_FTA_NAME)
  private String ftaName;

  public static final String SERIALIZED_NAME_SECTION232_PARAMETERS = "section232Parameters";
  @SerializedName(SERIALIZED_NAME_SECTION232_PARAMETERS)
  private TariffSearchSection232Parameters section232Parameters;

  public static final String SERIALIZED_NAME_EXEMPTIONS = "exemptions";
  @SerializedName(SERIALIZED_NAME_EXEMPTIONS)
  private List<TariffSearchExemption> exemptions;

  public static final String SERIALIZED_NAME_START_DATE = "startDate";
  @SerializedName(SERIALIZED_NAME_START_DATE)
  private LocalDate startDate;

  public static final String SERIALIZED_NAME_END_DATE = "endDate";
  @SerializedName(SERIALIZED_NAME_END_DATE)
  private LocalDate endDate;

  public TariffSearchRequest() {
  }

  public TariffSearchRequest shipFrom(String shipFrom) {
    this.shipFrom = shipFrom;
    return this;
  }

  /**
   * ISO 3166-1 alpha-2 country the goods are exported from.
   * @return shipFrom
   */
  @javax.annotation.Nonnull
  public String getShipFrom() {
    return shipFrom;
  }

  public void setShipFrom(String shipFrom) {
    this.shipFrom = shipFrom;
  }


  public TariffSearchRequest destinationCountry(String destinationCountry) {
    this.destinationCountry = destinationCountry;
    return this;
  }

  /**
   * ISO 3166-1 alpha-2 country of import. Must be a country with a tariff schedule; &#x60;US&#x60; when &#x60;shipmentType&#x60; is &#x60;postal&#x60;. 
   * @return destinationCountry
   */
  @javax.annotation.Nonnull
  public String getDestinationCountry() {
    return destinationCountry;
  }

  public void setDestinationCountry(String destinationCountry) {
    this.destinationCountry = destinationCountry;
  }


  public TariffSearchRequest countryOfOrigin(String countryOfOrigin) {
    this.countryOfOrigin = countryOfOrigin;
    return this;
  }

  /**
   * Optional. ISO 3166-1 alpha-2 country of manufacture.
   * @return countryOfOrigin
   */
  @javax.annotation.Nullable
  public String getCountryOfOrigin() {
    return countryOfOrigin;
  }

  public void setCountryOfOrigin(String countryOfOrigin) {
    this.countryOfOrigin = countryOfOrigin;
  }


  public TariffSearchRequest hsCode(String hsCode) {
    this.hsCode = hsCode;
    return this;
  }

  /**
   * The destination&#39;s national tariff code, 6 to 20 digits. Separators such as dots are removed. The code must exist in the destination&#39;s schedule at the length that schedule uses (10 digits for the US): a 6-digit subheading, or a national code the destination does not have, is &#x60;422 unknownHsCode&#x60;. 
   * @return hsCode
   */
  @javax.annotation.Nonnull
  public String getHsCode() {
    return hsCode;
  }

  public void setHsCode(String hsCode) {
    this.hsCode = hsCode;
  }


  public TariffSearchRequest title(String title) {
    this.title = title;
    return this;
  }

  /**
   * Optional. The product name.
   * @return title
   */
  @javax.annotation.Nullable
  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }


  public TariffSearchRequest manufacturerName(String manufacturerName) {
    this.manufacturerName = manufacturerName;
    return this;
  }

  /**
   * Optional. Echoed back unchanged; it does not affect the result. CVD/ADD rates are often producer-specific, and &#x60;cvds&#x60;/&#x60;adds&#x60; list every order for the lane with its own &#x60;manufacturerName&#x60;, so pick the row for your producer, or the \&quot;ALL COMPANIES\&quot; row if none matches. 
   * @return manufacturerName
   */
  @javax.annotation.Nullable
  public String getManufacturerName() {
    return manufacturerName;
  }

  public void setManufacturerName(String manufacturerName) {
    this.manufacturerName = manufacturerName;
  }


  public TariffSearchRequest shipmentType(ShipmentTypeEnum shipmentType) {
    this.shipmentType = shipmentType;
    return this;
  }

  /**
   * Optional, with no default. &#x60;postal&#x60; (US imports only) applies US inbound postal duty treatment: punitive duties only, no CVD/ADD or FTA. &#x60;courier&#x60;, or omitting the field, applies standard duty treatment. 
   * @return shipmentType
   */
  @javax.annotation.Nullable
  public ShipmentTypeEnum getShipmentType() {
    return shipmentType;
  }

  public void setShipmentType(ShipmentTypeEnum shipmentType) {
    this.shipmentType = shipmentType;
  }


  public TariffSearchRequest preferenceProgramApplicable(Boolean preferenceProgramApplicable) {
    this.preferenceProgramApplicable = preferenceProgramApplicable;
    return this;
  }

  /**
   * Optional. When &#x60;true&#x60;, the top-level &#x60;effectiveRate&#x60; is only the selected preferential (FTA) rate: the rate for &#x60;ftaName&#x60; if given, otherwise the lowest percentage FTA rate. The full duty breakdown is still returned. Ignored for &#x60;postal&#x60;. 
   * @return preferenceProgramApplicable
   */
  @javax.annotation.Nullable
  public Boolean getPreferenceProgramApplicable() {
    return preferenceProgramApplicable;
  }

  public void setPreferenceProgramApplicable(Boolean preferenceProgramApplicable) {
    this.preferenceProgramApplicable = preferenceProgramApplicable;
  }


  public TariffSearchRequest ftaName(String ftaName) {
    this.ftaName = ftaName;
    return this;
  }

  /**
   * Optional, and read only when &#x60;preferenceProgramApplicable&#x60; is &#x60;true&#x60;. A name that matches none of the product&#39;s FTA rates is a &#x60;422 unsupportedRoute&#x60;. 
   * @return ftaName
   */
  @javax.annotation.Nullable
  public String getFtaName() {
    return ftaName;
  }

  public void setFtaName(String ftaName) {
    this.ftaName = ftaName;
  }


  public TariffSearchRequest section232Parameters(TariffSearchSection232Parameters section232Parameters) {
    this.section232Parameters = section232Parameters;
    return this;
  }

  /**
   * Get section232Parameters
   * @return section232Parameters
   */
  @javax.annotation.Nullable
  public TariffSearchSection232Parameters getSection232Parameters() {
    return section232Parameters;
  }

  public void setSection232Parameters(TariffSearchSection232Parameters section232Parameters) {
    this.section232Parameters = section232Parameters;
  }


  public TariffSearchRequest exemptions(List<TariffSearchExemption> exemptions) {
    this.exemptions = exemptions;
    return this;
  }

  public TariffSearchRequest addExemptionsItem(TariffSearchExemption exemptionsItem) {
    if (this.exemptions == null) {
      this.exemptions = new ArrayList<>();
    }
    this.exemptions.add(exemptionsItem);
    return this;
  }

  /**
   * Optional. Punitive-duty exemptions claimed, each a flag named for its Chapter 99 provision. A claim only satisfies the exemption&#39;s claim requirement; whether it applies still depends on the exemption&#39;s own rules. 
   * @return exemptions
   */
  @javax.annotation.Nullable
  public List<TariffSearchExemption> getExemptions() {
    return exemptions;
  }

  public void setExemptions(List<TariffSearchExemption> exemptions) {
    this.exemptions = exemptions;
  }


  public TariffSearchRequest startDate(LocalDate startDate) {
    this.startDate = startDate;
    return this;
  }

  /**
   * Optional. The first effective date to search, &#x60;YYYY-MM-DD&#x60;; the first snapshot is the one in effect on this date. Defaults to today. Omit both dates for a single snapshot at today&#39;s rates. 
   * @return startDate
   */
  @javax.annotation.Nullable
  public LocalDate getStartDate() {
    return startDate;
  }

  public void setStartDate(LocalDate startDate) {
    this.startDate = startDate;
  }


  public TariffSearchRequest endDate(LocalDate endDate) {
    this.endDate = endDate;
    return this;
  }

  /**
   * Optional. The last effective date to search, &#x60;YYYY-MM-DD&#x60;. Defaults to today. Must not be before &#x60;startDate&#x60; (&#x60;400 invalidRequest&#x60;). The response adds a snapshot for each date after &#x60;startDate&#x60;, up to this one, on which the tariff engine reports a change. 
   * @return endDate
   */
  @javax.annotation.Nullable
  public LocalDate getEndDate() {
    return endDate;
  }

  public void setEndDate(LocalDate endDate) {
    this.endDate = endDate;
  }

  /**
   * A container for additional, undeclared properties.
   * This is a holder for any undeclared properties as specified with
   * the 'additionalProperties' keyword in the OAS document.
   */
  private Map<String, Object> additionalProperties;

  /**
   * Set the additional (undeclared) property with the specified name and value.
   * If the property does not already exist, create it otherwise replace it.
   *
   * @param key name of the property
   * @param value value of the property
   * @return the TariffSearchRequest instance itself
   */
  public TariffSearchRequest putAdditionalProperty(String key, Object value) {
    if (this.additionalProperties == null) {
        this.additionalProperties = new HashMap<String, Object>();
    }
    this.additionalProperties.put(key, value);
    return this;
  }

  /**
   * Return the additional (undeclared) property.
   *
   * @return a map of objects
   */
  public Map<String, Object> getAdditionalProperties() {
    return additionalProperties;
  }

  /**
   * Return the additional (undeclared) property with the specified name.
   *
   * @param key name of the property
   * @return an object
   */
  public Object getAdditionalProperty(String key) {
    if (this.additionalProperties == null) {
        return null;
    }
    return this.additionalProperties.get(key);
  }


  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    TariffSearchRequest tariffSearchRequest = (TariffSearchRequest) o;
    return Objects.equals(this.shipFrom, tariffSearchRequest.shipFrom) &&
        Objects.equals(this.destinationCountry, tariffSearchRequest.destinationCountry) &&
        Objects.equals(this.countryOfOrigin, tariffSearchRequest.countryOfOrigin) &&
        Objects.equals(this.hsCode, tariffSearchRequest.hsCode) &&
        Objects.equals(this.title, tariffSearchRequest.title) &&
        Objects.equals(this.manufacturerName, tariffSearchRequest.manufacturerName) &&
        Objects.equals(this.shipmentType, tariffSearchRequest.shipmentType) &&
        Objects.equals(this.preferenceProgramApplicable, tariffSearchRequest.preferenceProgramApplicable) &&
        Objects.equals(this.ftaName, tariffSearchRequest.ftaName) &&
        Objects.equals(this.section232Parameters, tariffSearchRequest.section232Parameters) &&
        Objects.equals(this.exemptions, tariffSearchRequest.exemptions) &&
        Objects.equals(this.startDate, tariffSearchRequest.startDate) &&
        Objects.equals(this.endDate, tariffSearchRequest.endDate)&&
        Objects.equals(this.additionalProperties, tariffSearchRequest.additionalProperties);
  }

  @Override
  public int hashCode() {
    return Objects.hash(shipFrom, destinationCountry, countryOfOrigin, hsCode, title, manufacturerName, shipmentType, preferenceProgramApplicable, ftaName, section232Parameters, exemptions, startDate, endDate, additionalProperties);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class TariffSearchRequest {\n");
    sb.append("    shipFrom: ").append(toIndentedString(shipFrom)).append("\n");
    sb.append("    destinationCountry: ").append(toIndentedString(destinationCountry)).append("\n");
    sb.append("    countryOfOrigin: ").append(toIndentedString(countryOfOrigin)).append("\n");
    sb.append("    hsCode: ").append(toIndentedString(hsCode)).append("\n");
    sb.append("    title: ").append(toIndentedString(title)).append("\n");
    sb.append("    manufacturerName: ").append(toIndentedString(manufacturerName)).append("\n");
    sb.append("    shipmentType: ").append(toIndentedString(shipmentType)).append("\n");
    sb.append("    preferenceProgramApplicable: ").append(toIndentedString(preferenceProgramApplicable)).append("\n");
    sb.append("    ftaName: ").append(toIndentedString(ftaName)).append("\n");
    sb.append("    section232Parameters: ").append(toIndentedString(section232Parameters)).append("\n");
    sb.append("    exemptions: ").append(toIndentedString(exemptions)).append("\n");
    sb.append("    startDate: ").append(toIndentedString(startDate)).append("\n");
    sb.append("    endDate: ").append(toIndentedString(endDate)).append("\n");
    sb.append("    additionalProperties: ").append(toIndentedString(additionalProperties)).append("\n");
    sb.append("}");
    return sb.toString();
  }

  /**
   * Convert the given object to string with each line indented by 4 spaces
   * (except the first line).
   */
  private String toIndentedString(Object o) {
    if (o == null) {
      return "null";
    }
    return o.toString().replace("\n", "\n    ");
  }


  public static HashSet<String> openapiFields;
  public static HashSet<String> openapiRequiredFields;

  static {
    // a set of all properties/fields (JSON key names)
    openapiFields = new HashSet<String>();
    openapiFields.add("shipFrom");
    openapiFields.add("destinationCountry");
    openapiFields.add("countryOfOrigin");
    openapiFields.add("hsCode");
    openapiFields.add("title");
    openapiFields.add("manufacturerName");
    openapiFields.add("shipmentType");
    openapiFields.add("preferenceProgramApplicable");
    openapiFields.add("ftaName");
    openapiFields.add("section232Parameters");
    openapiFields.add("exemptions");
    openapiFields.add("startDate");
    openapiFields.add("endDate");

    // a set of required properties/fields (JSON key names)
    openapiRequiredFields = new HashSet<String>();
    openapiRequiredFields.add("shipFrom");
    openapiRequiredFields.add("destinationCountry");
    openapiRequiredFields.add("hsCode");
  }

  /**
   * Validates the JSON Element and throws an exception if issues found
   *
   * @param jsonElement JSON Element
   * @throws IOException if the JSON Element is invalid with respect to TariffSearchRequest
   */
  public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      if (jsonElement == null) {
        if (!TariffSearchRequest.openapiRequiredFields.isEmpty()) { // has required fields but JSON element is null
          throw new IllegalArgumentException(String.format("The required field(s) %s in TariffSearchRequest is not found in the empty JSON string", TariffSearchRequest.openapiRequiredFields.toString()));
        }
      }

      // check to make sure all required properties/fields are present in the JSON string
      for (String requiredField : TariffSearchRequest.openapiRequiredFields) {
        if (jsonElement.getAsJsonObject().get(requiredField) == null) {
          throw new IllegalArgumentException(String.format("The required field `%s` is not found in the JSON string: %s", requiredField, jsonElement.toString()));
        }
      }
        JsonObject jsonObj = jsonElement.getAsJsonObject();
      if (!jsonObj.get("shipFrom").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `shipFrom` to be a primitive type in the JSON string but got `%s`", jsonObj.get("shipFrom").toString()));
      }
      if (!jsonObj.get("destinationCountry").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `destinationCountry` to be a primitive type in the JSON string but got `%s`", jsonObj.get("destinationCountry").toString()));
      }
      if ((jsonObj.get("countryOfOrigin") != null && !jsonObj.get("countryOfOrigin").isJsonNull()) && !jsonObj.get("countryOfOrigin").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `countryOfOrigin` to be a primitive type in the JSON string but got `%s`", jsonObj.get("countryOfOrigin").toString()));
      }
      if (!jsonObj.get("hsCode").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `hsCode` to be a primitive type in the JSON string but got `%s`", jsonObj.get("hsCode").toString()));
      }
      if ((jsonObj.get("title") != null && !jsonObj.get("title").isJsonNull()) && !jsonObj.get("title").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `title` to be a primitive type in the JSON string but got `%s`", jsonObj.get("title").toString()));
      }
      if ((jsonObj.get("manufacturerName") != null && !jsonObj.get("manufacturerName").isJsonNull()) && !jsonObj.get("manufacturerName").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `manufacturerName` to be a primitive type in the JSON string but got `%s`", jsonObj.get("manufacturerName").toString()));
      }
      if ((jsonObj.get("shipmentType") != null && !jsonObj.get("shipmentType").isJsonNull()) && !jsonObj.get("shipmentType").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `shipmentType` to be a primitive type in the JSON string but got `%s`", jsonObj.get("shipmentType").toString()));
      }
      // validate the optional field `shipmentType`
      if (jsonObj.get("shipmentType") != null && !jsonObj.get("shipmentType").isJsonNull()) {
        ShipmentTypeEnum.validateJsonElement(jsonObj.get("shipmentType"));
      }
      if ((jsonObj.get("ftaName") != null && !jsonObj.get("ftaName").isJsonNull()) && !jsonObj.get("ftaName").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `ftaName` to be a primitive type in the JSON string but got `%s`", jsonObj.get("ftaName").toString()));
      }
      // ensure the optional json data is an array if present
      if (jsonObj.get("exemptions") != null && !jsonObj.get("exemptions").isJsonNull() && !jsonObj.get("exemptions").isJsonArray()) {
        throw new IllegalArgumentException(String.format("Expected the field `exemptions` to be an array in the JSON string but got `%s`", jsonObj.get("exemptions").toString()));
      }
  }

  public static class CustomTypeAdapterFactory implements TypeAdapterFactory {
    @SuppressWarnings("unchecked")
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
       if (!TariffSearchRequest.class.isAssignableFrom(type.getRawType())) {
         return null; // this class only serializes 'TariffSearchRequest' and its subtypes
       }
       final TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
       final TypeAdapter<TariffSearchRequest> thisAdapter
                        = gson.getDelegateAdapter(this, TypeToken.get(TariffSearchRequest.class));

       return (TypeAdapter<T>) new TypeAdapter<TariffSearchRequest>() {
           @Override
           public void write(JsonWriter out, TariffSearchRequest value) throws IOException {
             JsonObject obj = thisAdapter.toJsonTree(value).getAsJsonObject();
             obj.remove("additionalProperties");
             // serialize additional properties
             if (value.getAdditionalProperties() != null) {
               for (Map.Entry<String, Object> entry : value.getAdditionalProperties().entrySet()) {
                 if (entry.getValue() instanceof String)
                   obj.addProperty(entry.getKey(), (String) entry.getValue());
                 else if (entry.getValue() instanceof Number)
                   obj.addProperty(entry.getKey(), (Number) entry.getValue());
                 else if (entry.getValue() instanceof Boolean)
                   obj.addProperty(entry.getKey(), (Boolean) entry.getValue());
                 else if (entry.getValue() instanceof Character)
                   obj.addProperty(entry.getKey(), (Character) entry.getValue());
                 else {
                   JsonElement jsonElement = gson.toJsonTree(entry.getValue());
                   if (jsonElement.isJsonArray()) {
                     obj.add(entry.getKey(), jsonElement.getAsJsonArray());
                   } else {
                     obj.add(entry.getKey(), jsonElement.getAsJsonObject());
                   }
                 }
               }
             }
             elementAdapter.write(out, obj);
           }

           @Override
           public TariffSearchRequest read(JsonReader in) throws IOException {
             JsonElement jsonElement = elementAdapter.read(in);
             validateJsonElement(jsonElement);
             JsonObject jsonObj = jsonElement.getAsJsonObject();
             // store additional fields in the deserialized instance
             TariffSearchRequest instance = thisAdapter.fromJsonTree(jsonObj);
             for (Map.Entry<String, JsonElement> entry : jsonObj.entrySet()) {
               if (!openapiFields.contains(entry.getKey())) {
                 if (entry.getValue().isJsonPrimitive()) { // primitive type
                   if (entry.getValue().getAsJsonPrimitive().isString())
                     instance.putAdditionalProperty(entry.getKey(), entry.getValue().getAsString());
                   else if (entry.getValue().getAsJsonPrimitive().isNumber())
                     instance.putAdditionalProperty(entry.getKey(), entry.getValue().getAsNumber());
                   else if (entry.getValue().getAsJsonPrimitive().isBoolean())
                     instance.putAdditionalProperty(entry.getKey(), entry.getValue().getAsBoolean());
                   else
                     throw new IllegalArgumentException(String.format("The field `%s` has unknown primitive type. Value: %s", entry.getKey(), entry.getValue().toString()));
                 } else if (entry.getValue().isJsonArray()) {
                     instance.putAdditionalProperty(entry.getKey(), gson.fromJson(entry.getValue(), List.class));
                 } else { // JSON object
                     instance.putAdditionalProperty(entry.getKey(), gson.fromJson(entry.getValue(), HashMap.class));
                 }
               }
             }
             return instance;
           }

       }.nullSafe();
    }
  }

  /**
   * Create an instance of TariffSearchRequest given an JSON string
   *
   * @param jsonString JSON string
   * @return An instance of TariffSearchRequest
   * @throws IOException if the JSON string is invalid with respect to TariffSearchRequest
   */
  public static TariffSearchRequest fromJson(String jsonString) throws IOException {
    return JSON.getGson().fromJson(jsonString, TariffSearchRequest.class);
  }

  /**
   * Convert an instance of TariffSearchRequest to an JSON string
   *
   * @return JSON string
   */
  public String toJson() {
    return JSON.getGson().toJson(this);
  }
}

