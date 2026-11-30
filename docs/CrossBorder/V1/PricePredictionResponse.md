

# PricePredictionResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**currency** | **String** | ISO 4217. Defaults to &#x60;USD&#x60; when omitted. |  |
|**basis** | [**BasisEnum**](#BasisEnum) | Not a transaction value. Must not be used as a declared value on a customs entry.  |  |
|**unit** | [**UnitEnum**](#UnitEnum) | What the range is priced per — an item, a pack, or a kilogram. |  [optional] |
|**priceRange** | **PriceRange** |  |  |
|**confidence** | **BigDecimal** | A value from &#x60;0&#x60; to &#x60;1&#x60; inclusive, always returned to 2 decimal places.  Ranked and comparable within a single response, but not a calibrated probability: values do not sum to 1 and should not be treated as likelihoods.  |  [optional] |



## Enum: BasisEnum

| Name | Value |
|---- | -----|
| MARKET_ESTIMATE | &quot;marketEstimate&quot; |



## Enum: UnitEnum

| Name | Value |
|---- | -----|
| PER_ITEM | &quot;perItem&quot; |
| PER_PACK | &quot;perPack&quot; |
| PER_KG | &quot;perKg&quot; |



