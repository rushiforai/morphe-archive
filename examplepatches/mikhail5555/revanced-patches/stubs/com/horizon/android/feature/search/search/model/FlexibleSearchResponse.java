package com.horizon.android.feature.search.search.model;
import java.util.List; import com.horizon.android.core.datamodel.search.*; import com.horizon.android.feature.search.search.api.RecommendedCategoryDataDto;
public final class FlexibleSearchResponse {
  public FlexibleSearchResponse(List<SearchResultItem> i, Histograms h, Boolean b, String c, Boolean e, RecommendedCategoryDataDto r){}
  public final List<SearchResultItem> getItems(){return null;} public final Histograms getSearchHistograms(){return null;} public final Boolean getBigViewAllowed(){return null;}
  public final String getCorrelationId(){return null;} public final Boolean getHasErrors(){return null;} public final RecommendedCategoryDataDto getRecommendCategoryData(){return null;} }
