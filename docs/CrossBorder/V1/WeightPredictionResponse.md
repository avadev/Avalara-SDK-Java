

# WeightPredictionResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**unit** | [**UnitEnum**](#UnitEnum) | Unit of &#x60;weightRange.min&#x60; and &#x60;weightRange.max&#x60;, echoing the requested &#x60;unit&#x60;. Scopes the whole response; not nested inside &#x60;weightRange&#x60;. The underlying estimate is in kilograms (kg) and converted to this unit.  |  |
|**basis** | [**BasisEnum**](#BasisEnum) | An estimate. Must be replaced by an actual measurement before a declaration.  |  |
|**weightRange** | **WeightRange** |  |  |
|**confidence** | **BigDecimal** | A value from &#x60;0&#x60; to &#x60;1&#x60; inclusive, always returned to 2 decimal places.  Ranked and comparable within a single response, but not a calibrated probability: values do not sum to 1 and should not be treated as likelihoods.  |  [optional] |



## Enum: UnitEnum

| Name | Value |
|---- | -----|
| G | &quot;g&quot; |
| KG | &quot;kg&quot; |



## Enum: BasisEnum

| Name | Value |
|---- | -----|
| CATEGORY_ESTIMATE | &quot;categoryEstimate&quot; |



