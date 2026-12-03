package org.chordsoft.chezmoi.data.api

import com.google.gson.JsonElement
import okhttp3.ResponseBody
import org.chordsoft.chezmoi.data.model.Address
import org.chordsoft.chezmoi.data.model.HlmData
import org.chordsoft.chezmoi.data.model.IrisStats
import org.chordsoft.chezmoi.data.model.PoiStats
import org.chordsoft.chezmoi.data.model.Rpls
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface ApiService {
    @GET("hlm")
    suspend fun getHlmTele(
        @Query("south")
        south: Double,
        @Query("west")
        west: Double,
        @Query("north")
        north: Double,
        @Query("east")
        east: Double,
        @Query("zoom")
        zoom: Float
    ): ApiResponse<List<HlmData.HlmTele>>

    @GET("hlm")
    suspend fun getHlmWide(
        @Query("south")
        south: Double,
        @Query("west")
        west: Double,
        @Query("north")
        north: Double,
        @Query("east")
        east: Double,
        @Query("zoom")
        zoom: Float
    ): ApiResponse<List<HlmData.HlmWide>>

    @GET("hlm")
    suspend fun getHlmCity(
        @Query("south")
        south: Double,
        @Query("west")
        west: Double,
        @Query("north")
        north: Double,
        @Query("east")
        east: Double,
        @Query("zoom")
        zoom: Float
    ): ApiResponse<List<HlmData.HlmCity>>

    @GET("rpls_clusters")
    suspend fun getRpls(
        @Query("south")
        south: Double,
        @Query("west")
        west: Double,
        @Query("north")
        north: Double,
        @Query("east")
        east: Double,
        @Query("zoom")
        zoom: Float
    ): ApiResponse<JsonElement>

    @GET("admin_tile2")
    suspend fun getAdminTile2(
        @Query("min_lng")
        minLng: Double,
        @Query("min_lat")
        minLat: Double,
        @Query("max_lng")
        maxLng: Double,
        @Query("max_lat")
        maxLat: Double,
        @Query("table")
        table: String,
        @Query("zoom")
        zoom: Float
    ): ApiResponse<JsonElement>

    @GET("rpls_details")
    suspend fun getRplsDetails(
        @Query("id")
        id: Int
    ): ApiResponse<Rpls>

    @GET("search_address")
    suspend fun searchAddress(
        @Query("q")
        query: String
    ): ApiResponse<List<Address>>

    @GET
    suspend fun searchAddress2(
        @Url url: String,
        @Query("q") query: String,
        @Query("type") type: String = "housenumber",
        @Query("limit") limit: Int = 5
    ): GeoJsonResponse

    @GET("iris_stats")
    suspend fun irisStats(
        @Query("lat")
        lat: Double,
        @Query("lng")
        lng: Double
    ): ApiResponse<IrisStats?>

    @GET("iris_stats_by_id/{id}")
    suspend fun getIris(
        @Path("id")
        id: Int
    ): ApiResponse<IrisStats?>

    @GET("poi_stats")
    suspend fun poiStats(
        @Query("lat")
        lat: Double,
        @Query("lng")
        lng: Double
    ): ApiResponse<PoiStats?>
}
