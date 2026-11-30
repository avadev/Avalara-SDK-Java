

# ClassificationRequest


## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**title** | **String** |  |  |
|**description** | **String** |  |  [optional] |
|**destinationCountry** | **String** | ISO 3166-1 alpha-2. |  |
|**categoryPaths** | **List&lt;String&gt;** | The product&#39;s merchandising categories, most general first — the breadcrumb a catalogue already holds. Optional everywhere, and worth sending: it moves classification a long way. The title &#x60;Dress&#x60; on its own resolves to 6204 (women&#39;s dresses); the same title under a cookware category lands outside apparel altogether.  One entry per category path. A category must not contain a semicolon (&#x60;;&#x60;); one that does is rejected.  Ignored by the prediction endpoints, which classify differently.  |  [optional] |
|**mode** | [**ModeEnum**](#ModeEnum) | Which classifier answers. &#x60;fast&#x60;, the default, is the standard classifier. &#x60;enhanced&#x60; uses a deeper classifier and may be noticeably slower. An &#x60;enhanced&#x60; request is only ever answered by the enhanced classifier: when it is unavailable or busy the response is &#x60;503 sourceUnavailable&#x60;, and when it cannot place the product it is &#x60;422 unclassifiableCommodity&#x60; — never the standard classifier&#39;s code. A successful response has the same shape for both. Any other value is a &#x60;400&#x60;.  |  [optional] |



## Enum: ModeEnum

| Name | Value |
|---- | -----|
| FAST | &quot;fast&quot; |
| ENHANCED | &quot;enhanced&quot; |



