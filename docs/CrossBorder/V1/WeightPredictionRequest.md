

# WeightPredictionRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**commodity** | **Commodity** |  |  |
|**unit** | [**UnitEnum**](#UnitEnum) | Unit for the returned &#x60;weightRange&#x60;. The estimate itself is always made in kilograms (kg) and converted to this unit (&#x60;g&#x60; &#x3D; kg × 1000); the choice does not change the estimate.  |  [optional] |
|**maxPredictions** | **Integer** | How many of the model&#39;s candidate estimates the range is built from.  Unlike &#x60;/coo-predictions&#x60;, this does not lengthen a list — the response is a range either way. Raising it widens the span to cover the alternatives the model also considered; lowering it narrows towards its single best answer, and at &#x60;1&#x60; the range collapses to a point where &#x60;min&#x60; equals &#x60;max&#x60;.  Expect wide ranges at the default: each extra candidate can widen the range several times over. For a narrower range, lower &#x60;maxPredictions&#x60;.  |  [optional] |



## Enum: UnitEnum

| Name | Value |
|---- | -----|
| G | &quot;g&quot; |
| KG | &quot;kg&quot; |



