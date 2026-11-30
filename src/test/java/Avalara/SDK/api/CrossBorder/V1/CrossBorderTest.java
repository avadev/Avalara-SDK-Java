/*
 * AvaTax Software Development Kit for Java (JRE)
 *
 * (c) 2004-2026 Avalara, Inc.
 *
 * For the full copyright and license information, please view the LICENSE
 * file that was distributed with this source code.
 *
 * Avalara Cross-Border Trade API
 *
 * Integration tests for the CrossBorder V1 APIs.
 */

package Avalara.SDK.api.CrossBorder.V1;

import Avalara.SDK.*;
import Avalara.SDK.model.CrossBorder.V1.*;
import io.github.cdimascio.dotenv.Dotenv;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.UUID;

/**
 * Integration tests for the Cross-Border Trade API.
 * Requires BEARER_TOKEN_CROSSBORDER. CROSSBORDER_ENVIRONMENT selects the target
 * (sandbox | qa | dev | production) and defaults to sandbox.
 */
public class CrossBorderTest {
    private static final String AVALARA_CLIENT = "SdkIntegrationTests; 1.0";
    private final ApiClient apiClient;

    public CrossBorderTest() throws Exception {
        apiClient = new ApiClient(getConfiguration());
    }

    private static Configuration getConfiguration() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().ignoreIfMalformed().load();
        Configuration configuration = new Configuration();
        configuration.setAppName("Test");
        configuration.setAppVersion("1.0");
        configuration.setMachineName("LocalBox");
        configuration.setTimeout(30000);
        configuration.setEnvironment(parseEnvironment(dotenv.get("CROSSBORDER_ENVIRONMENT")));
        configuration.setBearerToken(dotenv.get("BEARER_TOKEN_CROSSBORDER"));
        return configuration;
    }

    private static AvaTaxEnvironment parseEnvironment(String value) {
        if (value == null) {
            return AvaTaxEnvironment.Sandbox;
        }
        switch (value.toLowerCase()) {
            case "production":
                return AvaTaxEnvironment.Production;
            case "qa":
                return AvaTaxEnvironment.QA;
            case "dev":
                return AvaTaxEnvironment.DEV;
            default:
                return AvaTaxEnvironment.Sandbox;
        }
    }

    private static String correlationId() {
        return UUID.randomUUID().toString();
    }

    @Test
    public void testClassifyProduct() throws Exception {
        HsClassificationApi api = new HsClassificationApi(apiClient);
        HsClassificationApi.ClassifyProductRequest request = api.getClassifyProductRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setClassificationRequest(ClassificationRequest.fromJson("{"
                + "\"title\": \"Cotton dress\","
                + "\"description\": \"Women's sleeveless knee-length dress, 95% cotton, knitted jersey\","
                + "\"destinationCountry\": \"US\","
                + "\"categoryPaths\": [\"Apparel > Women > Dresses\"]}"));

        ClassificationResponse result = api.classifyProduct(request);

        Assert.assertNotNull(result);
        Assert.assertEquals("US", result.getDestinationCountry());
        Assert.assertFalse(result.getPredictions().isEmpty());
    }

    @Test
    public void testCalculateLandedCost() throws Exception {
        DutiesAndTaxesApi api = new DutiesAndTaxesApi(apiClient);
        DutiesAndTaxesApi.CalculateLandedCostRequest request = api.getCalculateLandedCostRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setCalculationRequest(CalculationRequest.fromJson("{"
                + "\"destinationCountry\": \"US\","
                + "\"destinationRegion\": \"NY\","
                + "\"shipFrom\": \"CN\","
                + "\"currency\": \"USD\","
                + "\"shippingCost\": \"25.00\","
                + "\"items\": [{"
                + "  \"hsCode\": \"8471300100\","
                + "  \"quantity\": 1,"
                + "  \"unitValue\": \"899.00\","
                + "  \"countryOfOrigin\": \"CN\","
                + "  \"commodity\": {\"title\": \"Laptop\"}}]}"));

        CalculationResponse result = api.calculateLandedCost(request);

        Assert.assertNotNull(result);
        Assert.assertEquals("USD", result.getCurrency());
        Assert.assertFalse(result.getItems().isEmpty());
        Assert.assertNotNull(result.getCostComponents());
    }

    @Test
    public void testCheckRestrictions() throws Exception {
        RestrictionsApi api = new RestrictionsApi(apiClient);
        RestrictionsApi.CheckRestrictionsRequest request = api.getCheckRestrictionsRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setRestrictionRequest(RestrictionRequest.fromJson("{"
                + "\"destinationCountry\": \"US\","
                + "\"countryOfOrigin\": \"IN\","
                + "\"hsCode\": \"0306170041\","
                + "\"commodity\": {\"title\": \"Frozen peeled farmed whiteleg shrimp\"}}"));

        RestrictionResponse result = api.checkRestrictions(request);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getRestrictions());
    }

    @Test
    public void testScreenParties() throws Exception {
        String address = "{\"addressRaw\": \"10 Example Square, London, EC2A 1AF\", \"countryCode\": \"GB\"}";
        ScreeningsApi api = new ScreeningsApi(apiClient);
        ScreeningsApi.ScreenPartiesRequest request = api.getScreenPartiesRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setScreeningRequest(ScreeningRequest.fromJson("{\"parties\": ["
                + "{\"name\": \"Oliver Carter\", \"partyType\": \"person\", \"country\": \"GB\", \"addresses\": [" + address + "]},"
                + "{\"name\": \"Example Logistics Ltd\", \"partyType\": \"org\", \"country\": \"GB\", \"addresses\": [" + address + "]}]}"));

        ScreeningResponse result = api.screenParties(request);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getDecision());
        Assert.assertEquals(2, result.getResults().size());
    }

    @Test
    public void testPredictCountryOfOrigin() throws Exception {
        CountryOfOriginApi api = new CountryOfOriginApi(apiClient);
        CountryOfOriginApi.PredictCountryOfOriginRequest request = api.getPredictCountryOfOriginRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setCooPredictionRequest(CooPredictionRequest.fromJson("{\"commodity\": {"
                + "\"title\": \"Espresso machine\","
                + "\"description\": \"Electric pump espresso machine, 15 bar, with steam wand, household use\"}}"));

        CooPredictionResponse result = api.predictCountryOfOrigin(request);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.getPredictions().isEmpty());
    }

    @Test
    public void testPredictPrice() throws Exception {
        PriceEstimatesApi api = new PriceEstimatesApi(apiClient);
        PriceEstimatesApi.PredictPriceRequest request = api.getPredictPriceRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setPricePredictionRequest(PricePredictionRequest.fromJson("{"
                + "\"commodity\": {"
                + "  \"title\": \"Wireless earbuds\","
                + "  \"description\": \"True wireless Bluetooth earbuds with charging case and noise cancellation\"},"
                + "\"destinationCountry\": \"US\","
                + "\"currency\": \"USD\"}"));

        PricePredictionResponse result = api.predictPrice(request);

        Assert.assertNotNull(result);
        Assert.assertEquals("USD", result.getCurrency());
        Assert.assertNotNull(result.getPriceRange().getMin());
        Assert.assertNotNull(result.getPriceRange().getMax());
    }

    @Test
    public void testPredictWeight() throws Exception {
        WeightEstimatesApi api = new WeightEstimatesApi(apiClient);
        WeightEstimatesApi.PredictWeightRequest request = api.getPredictWeightRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setWeightPredictionRequest(WeightPredictionRequest.fromJson("{"
                + "\"commodity\": {\"title\": \"Laptop\", \"description\": \"14-inch laptop with aluminum chassis\"},"
                + "\"unit\": \"kg\"}"));

        WeightPredictionResponse result = api.predictWeight(request);

        Assert.assertNotNull(result);
        Assert.assertEquals(WeightPredictionResponse.UnitEnum.KG, result.getUnit());
        Assert.assertNotNull(result.getWeightRange());
    }

    @Test
    public void testEnhanceDescription() throws Exception {
        DescriptionsApi api = new DescriptionsApi(apiClient);
        DescriptionsApi.EnhanceDescriptionRequest request = api.getEnhanceDescriptionRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setDescriptionEnhanceRequest(DescriptionEnhanceRequest.fromJson("{"
                + "\"title\": \"Cotton dress\","
                + "\"description\": \"dress cotton womens knee length\"}"));

        DescriptionEnhanceResponse result = api.enhanceDescription(request);

        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getEnhancedDescription());
        Assert.assertFalse(result.getEnhancedDescription().isEmpty());
    }

    @Test
    public void testSearchTariffs() throws Exception {
        TariffSearchApi api = new TariffSearchApi(apiClient);
        TariffSearchApi.SearchTariffsRequest request = api.getSearchTariffsRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setTariffSearchRequest(TariffSearchRequest.fromJson("{"
                + "\"shipFrom\": \"VN\","
                + "\"destinationCountry\": \"MY\","
                + "\"countryOfOrigin\": \"VN\","
                + "\"hsCode\": \"7210702900\","
                + "\"title\": \"Coated steel sheet\"}"));

        List<TariffSnapshot> result = api.searchTariffs(request);

        Assert.assertNotNull(result);
        Assert.assertFalse(result.isEmpty());
        Assert.assertEquals("MY", result.get(0).getDestinationCountry());
    }

    @Test
    public void testSearchTariffsReversedDateWindowReturns400() throws Exception {
        TariffSearchApi api = new TariffSearchApi(apiClient);
        TariffSearchApi.SearchTariffsRequest request = api.getSearchTariffsRequest();
        request.setXCorrelationID(correlationId());
        request.setXAvalaraClient(AVALARA_CLIENT);
        request.setTariffSearchRequest(TariffSearchRequest.fromJson("{"
                + "\"shipFrom\": \"CN\","
                + "\"destinationCountry\": \"US\","
                + "\"hsCode\": \"8471300100\","
                + "\"startDate\": \"2026-06-01\","
                + "\"endDate\": \"2026-01-01\"}"));

        try {
            api.searchTariffs(request);
            Assert.fail("Expected an ApiException for a reversed date window");
        } catch (ApiException e) {
            Assert.assertEquals(400, e.getCode());
        }
    }
}
