

# CooPredictionResponse


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**basis** | [**BasisEnum**](#BasisEnum) | What the number is. &#x60;statisticalPrior&#x60; means aggregate trade data for the product category — not evidence about the shipment in hand.  |  |
|**predictions** | **List&lt;CooPrediction&gt;** | Ranked, highest confidence first. Empty when no country scores high enough to be useful.  |  |



## Enum: BasisEnum

| Name | Value |
|---- | -----|
| STATISTICAL_PRIOR | &quot;statisticalPrior&quot; |



