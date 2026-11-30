

# Commodity

Shared product descriptor. Identical shape across all endpoints.

## Properties

| Name | Type | Description | Notes |
|------------ | ------------- | ------------- | -------------|
|**title** | **String** |  |  |
|**description** | **String** | Strongly recommended. Construction and fibre composition drive both chapter and subheading selection and cannot be inferred from a title.  |  [optional] |
|**categoryPaths** | **List&lt;String&gt;** | The product&#39;s merchandising categories, most general first — the breadcrumb a catalogue already holds. Optional everywhere, and worth sending: it moves classification a long way. The title &#x60;Dress&#x60; on its own resolves to 6204 (women&#39;s dresses); the same title under a cookware category lands outside apparel altogether.  One entry per category path. A category must not contain a semicolon (&#x60;;&#x60;); one that does is rejected.  Ignored by the prediction endpoints, which classify differently.  |  [optional] |



