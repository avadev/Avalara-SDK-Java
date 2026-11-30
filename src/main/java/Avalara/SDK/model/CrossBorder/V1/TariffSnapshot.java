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
import Avalara.SDK.model.CrossBorder.V1.TariffSearchCvdAdd;
import Avalara.SDK.model.CrossBorder.V1.TariffSearchDuty;
import Avalara.SDK.model.CrossBorder.V1.TariffSearchRestriction;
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
 * One dated tariff snapshot for the product, returned whole; the response is an array of these in date order, starting at the window&#39;s first date. The request fields are echoed; everything else is as of &#x60;effectiveDate&#x60;.  &#x60;cvds&#x60; and &#x60;adds&#x60; are present only when &#x60;hasCVD&#x60; and &#x60;hasADD&#x60; are &#x60;true&#x60;. 
 */
@javax.annotation.Generated(value = "org.openapitools.codegen.languages.JavaClientCodegen", comments = "Generator version: 7.7.0")
public class TariffSnapshot {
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
   * Gets or Sets shipmentType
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

  public static final String SERIALIZED_NAME_EFFECTIVE_DATE = "effectiveDate";
  @SerializedName(SERIALIZED_NAME_EFFECTIVE_DATE)
  private LocalDate effectiveDate;

  public static final String SERIALIZED_NAME_EFFECTIVE_RATE = "effectiveRate";
  @SerializedName(SERIALIZED_NAME_EFFECTIVE_RATE)
  private String effectiveRate;

  public static final String SERIALIZED_NAME_EFFECTIVE_RATE_FORMULA = "effectiveRateFormula";
  @SerializedName(SERIALIZED_NAME_EFFECTIVE_RATE_FORMULA)
  private String effectiveRateFormula;

  public static final String SERIALIZED_NAME_DUTY = "duty";
  @SerializedName(SERIALIZED_NAME_DUTY)
  private TariffSearchDuty duty;

  public static final String SERIALIZED_NAME_HAS_RESTRICTIONS = "hasRestrictions";
  @SerializedName(SERIALIZED_NAME_HAS_RESTRICTIONS)
  private Boolean hasRestrictions;

  public static final String SERIALIZED_NAME_HAS_P_G_A = "hasPGA";
  @SerializedName(SERIALIZED_NAME_HAS_P_G_A)
  private Boolean hasPGA;

  public static final String SERIALIZED_NAME_RESTRICTIONS = "restrictions";
  @SerializedName(SERIALIZED_NAME_RESTRICTIONS)
  private List<TariffSearchRestriction> restrictions;

  public static final String SERIALIZED_NAME_HAS_C_V_D = "hasCVD";
  @SerializedName(SERIALIZED_NAME_HAS_C_V_D)
  private Boolean hasCVD;

  public static final String SERIALIZED_NAME_CVDS = "cvds";
  @SerializedName(SERIALIZED_NAME_CVDS)
  private List<TariffSearchCvdAdd> cvds;

  public static final String SERIALIZED_NAME_HAS_A_D_D = "hasADD";
  @SerializedName(SERIALIZED_NAME_HAS_A_D_D)
  private Boolean hasADD;

  public static final String SERIALIZED_NAME_ADDS = "adds";
  @SerializedName(SERIALIZED_NAME_ADDS)
  private List<TariffSearchCvdAdd> adds;

  public TariffSnapshot() {
  }

  public TariffSnapshot shipFrom(String shipFrom) {
    this.shipFrom = shipFrom;
    return this;
  }

  /**
   * Get shipFrom
   * @return shipFrom
   */
  @javax.annotation.Nullable
  public String getShipFrom() {
    return shipFrom;
  }

  public void setShipFrom(String shipFrom) {
    this.shipFrom = shipFrom;
  }


  public TariffSnapshot destinationCountry(String destinationCountry) {
    this.destinationCountry = destinationCountry;
    return this;
  }

  /**
   * Get destinationCountry
   * @return destinationCountry
   */
  @javax.annotation.Nullable
  public String getDestinationCountry() {
    return destinationCountry;
  }

  public void setDestinationCountry(String destinationCountry) {
    this.destinationCountry = destinationCountry;
  }


  public TariffSnapshot countryOfOrigin(String countryOfOrigin) {
    this.countryOfOrigin = countryOfOrigin;
    return this;
  }

  /**
   * Get countryOfOrigin
   * @return countryOfOrigin
   */
  @javax.annotation.Nullable
  public String getCountryOfOrigin() {
    return countryOfOrigin;
  }

  public void setCountryOfOrigin(String countryOfOrigin) {
    this.countryOfOrigin = countryOfOrigin;
  }


  public TariffSnapshot hsCode(String hsCode) {
    this.hsCode = hsCode;
    return this;
  }

  /**
   * The code the snapshot was computed for, with any separators removed.
   * @return hsCode
   */
  @javax.annotation.Nullable
  public String getHsCode() {
    return hsCode;
  }

  public void setHsCode(String hsCode) {
    this.hsCode = hsCode;
  }


  public TariffSnapshot title(String title) {
    this.title = title;
    return this;
  }

  /**
   * Get title
   * @return title
   */
  @javax.annotation.Nullable
  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }


  public TariffSnapshot manufacturerName(String manufacturerName) {
    this.manufacturerName = manufacturerName;
    return this;
  }

  /**
   * Get manufacturerName
   * @return manufacturerName
   */
  @javax.annotation.Nullable
  public String getManufacturerName() {
    return manufacturerName;
  }

  public void setManufacturerName(String manufacturerName) {
    this.manufacturerName = manufacturerName;
  }


  public TariffSnapshot shipmentType(ShipmentTypeEnum shipmentType) {
    this.shipmentType = shipmentType;
    return this;
  }

  /**
   * Get shipmentType
   * @return shipmentType
   */
  @javax.annotation.Nullable
  public ShipmentTypeEnum getShipmentType() {
    return shipmentType;
  }

  public void setShipmentType(ShipmentTypeEnum shipmentType) {
    this.shipmentType = shipmentType;
  }


  public TariffSnapshot effectiveDate(LocalDate effectiveDate) {
    this.effectiveDate = effectiveDate;
    return this;
  }

  /**
   * The effective date this snapshot describes.
   * @return effectiveDate
   */
  @javax.annotation.Nullable
  public LocalDate getEffectiveDate() {
    return effectiveDate;
  }

  public void setEffectiveDate(LocalDate effectiveDate) {
    this.effectiveDate = effectiveDate;
  }


  public TariffSnapshot effectiveRate(String effectiveRate) {
    this.effectiveRate = effectiveRate;
    return this;
  }

  /**
   * Total ad valorem duty as a decimal-fraction string (&#x60;\&quot;0.15\&quot;&#x60; is 15%): MFN, punitive and, where they apply, CVD/ADD. With &#x60;preferenceProgramApplicable&#x60;, it is only the selected FTA rate. With &#x60;postal&#x60;, it is only the punitive rates. Absent when a per-unit duty applies, since no single percentage then describes the duty. 
   * @return effectiveRate
   */
  @javax.annotation.Nullable
  public String getEffectiveRate() {
    return effectiveRate;
  }

  public void setEffectiveRate(String effectiveRate) {
    this.effectiveRate = effectiveRate;
  }


  public TariffSnapshot effectiveRateFormula(String effectiveRateFormula) {
    this.effectiveRateFormula = effectiveRateFormula;
    return this;
  }

  /**
   * How &#x60;effectiveRate&#x60; was assembled from the components below.
   * @return effectiveRateFormula
   */
  @javax.annotation.Nullable
  public String getEffectiveRateFormula() {
    return effectiveRateFormula;
  }

  public void setEffectiveRateFormula(String effectiveRateFormula) {
    this.effectiveRateFormula = effectiveRateFormula;
  }


  public TariffSnapshot duty(TariffSearchDuty duty) {
    this.duty = duty;
    return this;
  }

  /**
   * Get duty
   * @return duty
   */
  @javax.annotation.Nullable
  public TariffSearchDuty getDuty() {
    return duty;
  }

  public void setDuty(TariffSearchDuty duty) {
    this.duty = duty;
  }


  public TariffSnapshot hasRestrictions(Boolean hasRestrictions) {
    this.hasRestrictions = hasRestrictions;
    return this;
  }

  /**
   * Get hasRestrictions
   * @return hasRestrictions
   */
  @javax.annotation.Nullable
  public Boolean getHasRestrictions() {
    return hasRestrictions;
  }

  public void setHasRestrictions(Boolean hasRestrictions) {
    this.hasRestrictions = hasRestrictions;
  }


  public TariffSnapshot hasPGA(Boolean hasPGA) {
    this.hasPGA = hasPGA;
    return this;
  }

  /**
   * Whether a partner government agency requirement applies at the destination.
   * @return hasPGA
   */
  @javax.annotation.Nullable
  public Boolean getHasPGA() {
    return hasPGA;
  }

  public void setHasPGA(Boolean hasPGA) {
    this.hasPGA = hasPGA;
  }


  public TariffSnapshot restrictions(List<TariffSearchRestriction> restrictions) {
    this.restrictions = restrictions;
    return this;
  }

  public TariffSnapshot addRestrictionsItem(TariffSearchRestriction restrictionsItem) {
    if (this.restrictions == null) {
      this.restrictions = new ArrayList<>();
    }
    this.restrictions.add(restrictionsItem);
    return this;
  }

  /**
   * Get restrictions
   * @return restrictions
   */
  @javax.annotation.Nullable
  public List<TariffSearchRestriction> getRestrictions() {
    return restrictions;
  }

  public void setRestrictions(List<TariffSearchRestriction> restrictions) {
    this.restrictions = restrictions;
  }


  public TariffSnapshot hasCVD(Boolean hasCVD) {
    this.hasCVD = hasCVD;
    return this;
  }

  /**
   * Get hasCVD
   * @return hasCVD
   */
  @javax.annotation.Nullable
  public Boolean getHasCVD() {
    return hasCVD;
  }

  public void setHasCVD(Boolean hasCVD) {
    this.hasCVD = hasCVD;
  }


  public TariffSnapshot cvds(List<TariffSearchCvdAdd> cvds) {
    this.cvds = cvds;
    return this;
  }

  public TariffSnapshot addCvdsItem(TariffSearchCvdAdd cvdsItem) {
    if (this.cvds == null) {
      this.cvds = new ArrayList<>();
    }
    this.cvds.add(cvdsItem);
    return this;
  }

  /**
   * Countervailing duty orders that cover the product.
   * @return cvds
   */
  @javax.annotation.Nullable
  public List<TariffSearchCvdAdd> getCvds() {
    return cvds;
  }

  public void setCvds(List<TariffSearchCvdAdd> cvds) {
    this.cvds = cvds;
  }


  public TariffSnapshot hasADD(Boolean hasADD) {
    this.hasADD = hasADD;
    return this;
  }

  /**
   * Get hasADD
   * @return hasADD
   */
  @javax.annotation.Nullable
  public Boolean getHasADD() {
    return hasADD;
  }

  public void setHasADD(Boolean hasADD) {
    this.hasADD = hasADD;
  }


  public TariffSnapshot adds(List<TariffSearchCvdAdd> adds) {
    this.adds = adds;
    return this;
  }

  public TariffSnapshot addAddsItem(TariffSearchCvdAdd addsItem) {
    if (this.adds == null) {
      this.adds = new ArrayList<>();
    }
    this.adds.add(addsItem);
    return this;
  }

  /**
   * Anti-dumping duty orders that cover the product.
   * @return adds
   */
  @javax.annotation.Nullable
  public List<TariffSearchCvdAdd> getAdds() {
    return adds;
  }

  public void setAdds(List<TariffSearchCvdAdd> adds) {
    this.adds = adds;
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
   * @return the TariffSnapshot instance itself
   */
  public TariffSnapshot putAdditionalProperty(String key, Object value) {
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
    TariffSnapshot tariffSnapshot = (TariffSnapshot) o;
    return Objects.equals(this.shipFrom, tariffSnapshot.shipFrom) &&
        Objects.equals(this.destinationCountry, tariffSnapshot.destinationCountry) &&
        Objects.equals(this.countryOfOrigin, tariffSnapshot.countryOfOrigin) &&
        Objects.equals(this.hsCode, tariffSnapshot.hsCode) &&
        Objects.equals(this.title, tariffSnapshot.title) &&
        Objects.equals(this.manufacturerName, tariffSnapshot.manufacturerName) &&
        Objects.equals(this.shipmentType, tariffSnapshot.shipmentType) &&
        Objects.equals(this.effectiveDate, tariffSnapshot.effectiveDate) &&
        Objects.equals(this.effectiveRate, tariffSnapshot.effectiveRate) &&
        Objects.equals(this.effectiveRateFormula, tariffSnapshot.effectiveRateFormula) &&
        Objects.equals(this.duty, tariffSnapshot.duty) &&
        Objects.equals(this.hasRestrictions, tariffSnapshot.hasRestrictions) &&
        Objects.equals(this.hasPGA, tariffSnapshot.hasPGA) &&
        Objects.equals(this.restrictions, tariffSnapshot.restrictions) &&
        Objects.equals(this.hasCVD, tariffSnapshot.hasCVD) &&
        Objects.equals(this.cvds, tariffSnapshot.cvds) &&
        Objects.equals(this.hasADD, tariffSnapshot.hasADD) &&
        Objects.equals(this.adds, tariffSnapshot.adds)&&
        Objects.equals(this.additionalProperties, tariffSnapshot.additionalProperties);
  }

  @Override
  public int hashCode() {
    return Objects.hash(shipFrom, destinationCountry, countryOfOrigin, hsCode, title, manufacturerName, shipmentType, effectiveDate, effectiveRate, effectiveRateFormula, duty, hasRestrictions, hasPGA, restrictions, hasCVD, cvds, hasADD, adds, additionalProperties);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    sb.append("class TariffSnapshot {\n");
    sb.append("    shipFrom: ").append(toIndentedString(shipFrom)).append("\n");
    sb.append("    destinationCountry: ").append(toIndentedString(destinationCountry)).append("\n");
    sb.append("    countryOfOrigin: ").append(toIndentedString(countryOfOrigin)).append("\n");
    sb.append("    hsCode: ").append(toIndentedString(hsCode)).append("\n");
    sb.append("    title: ").append(toIndentedString(title)).append("\n");
    sb.append("    manufacturerName: ").append(toIndentedString(manufacturerName)).append("\n");
    sb.append("    shipmentType: ").append(toIndentedString(shipmentType)).append("\n");
    sb.append("    effectiveDate: ").append(toIndentedString(effectiveDate)).append("\n");
    sb.append("    effectiveRate: ").append(toIndentedString(effectiveRate)).append("\n");
    sb.append("    effectiveRateFormula: ").append(toIndentedString(effectiveRateFormula)).append("\n");
    sb.append("    duty: ").append(toIndentedString(duty)).append("\n");
    sb.append("    hasRestrictions: ").append(toIndentedString(hasRestrictions)).append("\n");
    sb.append("    hasPGA: ").append(toIndentedString(hasPGA)).append("\n");
    sb.append("    restrictions: ").append(toIndentedString(restrictions)).append("\n");
    sb.append("    hasCVD: ").append(toIndentedString(hasCVD)).append("\n");
    sb.append("    cvds: ").append(toIndentedString(cvds)).append("\n");
    sb.append("    hasADD: ").append(toIndentedString(hasADD)).append("\n");
    sb.append("    adds: ").append(toIndentedString(adds)).append("\n");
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
    openapiFields.add("effectiveDate");
    openapiFields.add("effectiveRate");
    openapiFields.add("effectiveRateFormula");
    openapiFields.add("duty");
    openapiFields.add("hasRestrictions");
    openapiFields.add("hasPGA");
    openapiFields.add("restrictions");
    openapiFields.add("hasCVD");
    openapiFields.add("cvds");
    openapiFields.add("hasADD");
    openapiFields.add("adds");

    // a set of required properties/fields (JSON key names)
    openapiRequiredFields = new HashSet<String>();
  }

  /**
   * Validates the JSON Element and throws an exception if issues found
   *
   * @param jsonElement JSON Element
   * @throws IOException if the JSON Element is invalid with respect to TariffSnapshot
   */
  public static void validateJsonElement(JsonElement jsonElement) throws IOException {
      if (jsonElement == null) {
        if (!TariffSnapshot.openapiRequiredFields.isEmpty()) { // has required fields but JSON element is null
          throw new IllegalArgumentException(String.format("The required field(s) %s in TariffSnapshot is not found in the empty JSON string", TariffSnapshot.openapiRequiredFields.toString()));
        }
      }
        JsonObject jsonObj = jsonElement.getAsJsonObject();
      if ((jsonObj.get("shipFrom") != null && !jsonObj.get("shipFrom").isJsonNull()) && !jsonObj.get("shipFrom").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `shipFrom` to be a primitive type in the JSON string but got `%s`", jsonObj.get("shipFrom").toString()));
      }
      if ((jsonObj.get("destinationCountry") != null && !jsonObj.get("destinationCountry").isJsonNull()) && !jsonObj.get("destinationCountry").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `destinationCountry` to be a primitive type in the JSON string but got `%s`", jsonObj.get("destinationCountry").toString()));
      }
      if ((jsonObj.get("countryOfOrigin") != null && !jsonObj.get("countryOfOrigin").isJsonNull()) && !jsonObj.get("countryOfOrigin").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `countryOfOrigin` to be a primitive type in the JSON string but got `%s`", jsonObj.get("countryOfOrigin").toString()));
      }
      if ((jsonObj.get("hsCode") != null && !jsonObj.get("hsCode").isJsonNull()) && !jsonObj.get("hsCode").isJsonPrimitive()) {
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
      if ((jsonObj.get("effectiveRate") != null && !jsonObj.get("effectiveRate").isJsonNull()) && !jsonObj.get("effectiveRate").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `effectiveRate` to be a primitive type in the JSON string but got `%s`", jsonObj.get("effectiveRate").toString()));
      }
      if ((jsonObj.get("effectiveRateFormula") != null && !jsonObj.get("effectiveRateFormula").isJsonNull()) && !jsonObj.get("effectiveRateFormula").isJsonPrimitive()) {
        throw new IllegalArgumentException(String.format("Expected the field `effectiveRateFormula` to be a primitive type in the JSON string but got `%s`", jsonObj.get("effectiveRateFormula").toString()));
      }
      // ensure the optional json data is an array if present
      if (jsonObj.get("restrictions") != null && !jsonObj.get("restrictions").isJsonNull() && !jsonObj.get("restrictions").isJsonArray()) {
        throw new IllegalArgumentException(String.format("Expected the field `restrictions` to be an array in the JSON string but got `%s`", jsonObj.get("restrictions").toString()));
      }
      // ensure the optional json data is an array if present
      if (jsonObj.get("cvds") != null && !jsonObj.get("cvds").isJsonNull() && !jsonObj.get("cvds").isJsonArray()) {
        throw new IllegalArgumentException(String.format("Expected the field `cvds` to be an array in the JSON string but got `%s`", jsonObj.get("cvds").toString()));
      }
      // ensure the optional json data is an array if present
      if (jsonObj.get("adds") != null && !jsonObj.get("adds").isJsonNull() && !jsonObj.get("adds").isJsonArray()) {
        throw new IllegalArgumentException(String.format("Expected the field `adds` to be an array in the JSON string but got `%s`", jsonObj.get("adds").toString()));
      }
  }

  public static class CustomTypeAdapterFactory implements TypeAdapterFactory {
    @SuppressWarnings("unchecked")
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
       if (!TariffSnapshot.class.isAssignableFrom(type.getRawType())) {
         return null; // this class only serializes 'TariffSnapshot' and its subtypes
       }
       final TypeAdapter<JsonElement> elementAdapter = gson.getAdapter(JsonElement.class);
       final TypeAdapter<TariffSnapshot> thisAdapter
                        = gson.getDelegateAdapter(this, TypeToken.get(TariffSnapshot.class));

       return (TypeAdapter<T>) new TypeAdapter<TariffSnapshot>() {
           @Override
           public void write(JsonWriter out, TariffSnapshot value) throws IOException {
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
           public TariffSnapshot read(JsonReader in) throws IOException {
             JsonElement jsonElement = elementAdapter.read(in);
             validateJsonElement(jsonElement);
             JsonObject jsonObj = jsonElement.getAsJsonObject();
             // store additional fields in the deserialized instance
             TariffSnapshot instance = thisAdapter.fromJsonTree(jsonObj);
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
   * Create an instance of TariffSnapshot given an JSON string
   *
   * @param jsonString JSON string
   * @return An instance of TariffSnapshot
   * @throws IOException if the JSON string is invalid with respect to TariffSnapshot
   */
  public static TariffSnapshot fromJson(String jsonString) throws IOException {
    return JSON.getGson().fromJson(jsonString, TariffSnapshot.class);
  }

  /**
   * Convert an instance of TariffSnapshot to an JSON string
   *
   * @return JSON string
   */
  public String toJson() {
    return JSON.getGson().toJson(this);
  }
}

