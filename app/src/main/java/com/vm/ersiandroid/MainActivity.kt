package com.vm.ersiandroid

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import com.arcgismaps.ApiKey
import com.arcgismaps.ArcGISEnvironment
import com.arcgismaps.Color
import com.arcgismaps.LicenseKey
import com.arcgismaps.LicenseResult
import com.arcgismaps.LoadStatus
import com.arcgismaps.data.Feature
import com.arcgismaps.data.FeatureQueryResult
import com.arcgismaps.data.FeatureTable
import com.arcgismaps.data.QueryFeatureFields
import com.arcgismaps.data.QueryParameters
import com.arcgismaps.data.ServiceFeatureTable
import com.arcgismaps.geometry.AreaUnit
import com.arcgismaps.geometry.GeodeticCurveType
import com.arcgismaps.geometry.Geometry
import com.arcgismaps.geometry.GeometryBuilder
import com.arcgismaps.geometry.GeometryEngine
import com.arcgismaps.geometry.GeometryType
import com.arcgismaps.geometry.Multipoint
import com.arcgismaps.geometry.Point
import com.arcgismaps.geometry.Polygon
import com.arcgismaps.geometry.PolygonBuilder
import com.arcgismaps.geometry.Polyline
import com.arcgismaps.geometry.SpatialReference
import com.arcgismaps.httpcore.authentication.ArcGISAuthenticationChallengeHandler
import com.arcgismaps.httpcore.authentication.ArcGISAuthenticationChallengeResponse
import com.arcgismaps.httpcore.authentication.OAuthUserConfiguration
import com.arcgismaps.httpcore.authentication.PregeneratedTokenCredential
import com.arcgismaps.httpcore.authentication.TokenInfo
import com.arcgismaps.mapping.ArcGISMap
import com.arcgismaps.mapping.PortalItem
import com.arcgismaps.mapping.Viewpoint
import com.arcgismaps.mapping.layers.FeatureLayer
import com.arcgismaps.mapping.layers.Layer
import com.arcgismaps.mapping.symbology.Renderer
import com.arcgismaps.mapping.symbology.SimpleFillSymbol
import com.arcgismaps.mapping.symbology.SimpleFillSymbolStyle
import com.arcgismaps.mapping.symbology.SimpleLineSymbol
import com.arcgismaps.mapping.symbology.SimpleLineSymbolStyle
import com.arcgismaps.mapping.symbology.SimpleMarkerSymbol
import com.arcgismaps.mapping.symbology.SimpleMarkerSymbolStyle
import com.arcgismaps.mapping.symbology.SimpleRenderer
import com.arcgismaps.mapping.symbology.TextSymbol
import com.arcgismaps.mapping.symbology.UniqueValue
import com.arcgismaps.mapping.symbology.UniqueValueRenderer
import com.arcgismaps.mapping.view.Graphic
import com.arcgismaps.mapping.view.GraphicsOverlay
import com.arcgismaps.mapping.view.ScreenCoordinate
import com.arcgismaps.mapping.view.geometryeditor.GeometryEditor
import com.arcgismaps.mapping.view.geometryeditor.VertexTool
import com.arcgismaps.portal.Portal
import com.vm.ersiandroid.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Timer
import kotlin.concurrent.timerTask


class MainActivity : ComponentActivity() {


    private var districtFeatureLayer: FeatureLayer? = null

    // set up data binding for the activity
    private val activityMainBinding: ActivityMainBinding by lazy {
        DataBindingUtil.setContentView(this, R.layout.activity_main)
    }

    private val mapView by lazy {
        activityMainBinding.mapView
    }
//    private val sceneView by lazy {
//        activityMainBinding.sceneView
//    }

    fun showError(s:String) {
        Log.d("TAG", "showError: $s")
    }

    private val portal by lazy {
        Portal("https://portalstg.scad.gov.ae/portal", Portal.Connection.Authenticated)
    }

    private val oAuthConfiguration by lazy {
        OAuthUserConfiguration(
            portalUrl = portal.url,
            clientId = "xRx1efAmO8DTh2xI",
            redirectUrl = "https://google.com"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

//        ArcGISEnvironment.apiKey = ApiKey.create(BuildConfig.API_KEY)
        ArcGISEnvironment.apiKey = ApiKey.create("AAPKdac197f8650a484aa13408fff3689970Or1lQ3e-m2s3BSQMBVnDBj8N4SFpAH5KEzKlN8rNNnZZKQjnt_kp-FmN-IYfGrJJ")


        val accessToken =
                    "mUgyPrX7xuZGJn5b2oC65vUSK65UaStrjL9cIQf-4sm7npr4l-yjJsZIsm8ylNSYyzAgE_UIqGUhUTsnSDGw-i4pnslLz30LBn1abRMmhx8qtHroYCQNXg9C8OzYHgDsr-oh309TgVnI3Tdb9CeA6A.."

//        ArcGISEnvironment.apiKey = ApiKey.create(accessToken)

                ArcGISEnvironment.authenticationManager.arcGISAuthenticationChallengeHandler =
                    ArcGISAuthenticationChallengeHandler { challenge ->
                        val tokenInfo =
                            TokenInfo(accessToken, Instant.now().plus(8, ChronoUnit.HOURS), true)

                        val preGeneratedTokenCredential =
                            PregeneratedTokenCredential(challenge.requestUrl, tokenInfo)
                        ArcGISAuthenticationChallengeResponse.ContinueWithCredential(
                            preGeneratedTokenCredential
                        )
                    }




        ArcGISEnvironment.configureArcGISHttpClient {
            interceptor {
                val originalRequest = it.request()
                println("url:"+originalRequest.url)
                println("headers:"+originalRequest.headers)
                println("method:"+originalRequest.method)
                println("parameters:"+originalRequest.parameters)
                it.proceed(originalRequest)
            }
        }

//        val map = ArcGISMap(BasemapStyle.ArcGISDarkGray)
//        mapView.map = ArcGISMap(BasemapStyle.ArcGISNavigation)

//        val portal = Portal("https://www.arcgis.com", Portal.Connection.Anonymous)

//        val itemId = "2401ded1d5764ae5890c6cb9a23b98cf"
        val itemId = "c50de463235e4161b206d000587af18b" //light
//        val itemId = "358ec1e175ea41c3bf5c68f0da11ae2b" //dark
//        val portalItem = PortalItem(portal, itemId)

        mapView.apply {
              map = ArcGISMap(PortalItem(Portal("https://www.arcgis.com", Portal.Connection.Anonymous), itemId))
//              map = ArcGISMap(PortalItem(Portal("https://arcgisdev.scad.gov.ae", Portal.Connection.Authenticated), itemId))
            graphicsOverlays.add(graphicsOverlay)

//            map = ArcGISMap(BasemapStyle.ArcGISNavigation)
            selectionProperties.color = Color.green
            // set an on touch listener on the map view
            lifecycleScope.launch {
                onSingleTapConfirmed.collect { tapEvent ->
                    // get the tapped coordinate
                    val screenCoordinate = tapEvent.screenCoordinate
                    getSelectedFeatureLayer(screenCoordinate)
                }
            }
        }

        // set MapView's geometry editor to sketch on map
        mapView.geometryEditor = geometryEditor


//        mapView.setViewpoint(Viewpoint(24.485, 54.39, 179757.5))

        lifecycle.addObserver(activityMainBinding.mapView)

        findViewById<Button>(R.id.button1).setOnClickListener {
            license()
//            if(!geometryEditor.isStarted.value) {
//                startGeometry()
//            }else{
//                stopGeometry()
//            }

//            try {
//                lifecycleScope.launch {
//                    loadLayerDistrict("")
//                }
//            } catch (e:Exception){
//                e.printStackTrace()
//                toast("Unable to load district layer","error")
//            }
        }
        findViewById<Button>(R.id.button2).setOnClickListener {
//            lifecycleScope.launch {
//                loadHouseholdPopulationLayer("https://arcgisstg.scad.gov.ae/server/rest/services/Hosted/OFFICIAL_REALESTATE_DOT_DENSITY20230901_MOBILE/FeatureServer/0")
//            }

            val uniqueValueRenderer = UniqueValueRenderer(
                fieldNames = mutableListOf("BUILDING_NUMBER")
            ).apply {
                uniqueValues.addAll(
                    listOf(
                        UniqueValue(
                            description = "BUILDING_NUMBER",
                            label = "BUILDING_NUMBER",
//                            values = listOf("NON_UAE"),
                            symbol = SimpleMarkerSymbol(
                                SimpleMarkerSymbolStyle.Circle,
                                parseColor("#d75e5d"),
                                4f
                            )
                        ),
                    )
                )
            }

            loadLayer( "https://arcgisstg.scad.gov.ae/server/rest/services/Hosted/OFFICIAL_REALESTATE_DOT_DENSITY20230901_MOBILE/FeatureServer/0", null,null)

        }
        findViewById<Button>(R.id.button3).setOnClickListener {

            lifecycleScope.launch {
            val portal = Portal("https://portaldev.scad.gov.ae", Portal.Connection.Authenticated)
//            val portal = Portal("https://arcgisdev.scad.gov.ae", Portal.Connection.Authenticated)
                var portalItem = PortalItem(portal, "481f78cccd804467b908b65d70608657")

//            val portal = Portal("https://www.arcgis.com", Portal.Connection.Anonymous)
//                var portalItem = PortalItem(portal, "41281c51f9de45edaf1c8ed44bb10e30")



//                portal.loadStatus.collect { loadStatus ->
//                Log.d("TAG", "license loadStatus: $loadStatus")
//                if (loadStatus == LoadStatus.Loaded) {
//
//                    // fetch LicenseInfo from the portal
//                    val licenseInfo = portal.fetchLicenseInfo().getOrElse { error ->portal
//                        showError("Error fetching licenseInfo: ${error.message}")
//                        return@collect
//                    }
//
//                    // license the app using the license info
//                    val licenseResult = ArcGISEnvironment.setLicense(licenseInfo)
//                    Log.d("TAG", "License: ${licenseResult.toString()}")
//                }
//            }

                portalItem.load().onSuccess {


                    val map = ArcGISMap(portalItem)




                    mapView.map = map
//                    val featureLayer = FeatureLayer.createWithItem(portalItem)
//                    mapView.map?.operationalLayers?.add(featureLayer)
                }.onFailure { throwable ->
                    println("${throwable.message}")
                    throwable.printStackTrace()
                }
            }


//            drawDistrictGeometry()


//            val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
//            StrictMode.setThreadPolicy(policy)

        }
        mapView.setViewpoint(Viewpoint(24.485, 54.39, 179757.5))

/*        ArcGISEnvironment.authenticationManager.arcGISAuthenticationChallengeHandler =
            ArcGISAuthenticationChallengeHandler { challenge ->
                val tokenInfo =
                    TokenInfo(accessToken, Instant.now().plus(8, ChronoUnit.HOURS), true)

                val preGeneratedTokenCredential =
                    PregeneratedTokenCredential(challenge.requestUrl, tokenInfo)
                ArcGISAuthenticationChallengeResponse.ContinueWithCredential(
                    preGeneratedTokenCredential
                )
            }*/


        Timer().schedule(timerTask {

        }, 200)


    }

    private fun license(){

        val licenseKey = LicenseKey.create("runtimelite,1000,rud3313197949,none,6PB3LNBHPFEHPGXX3146")!!
        val licenseExtensions = listOf<LicenseKey>(
//                LicenseKey.create("runtimesmpna,1000,rud#########,day-month-year,####################")!!,
//                LicenseKey.create("runtimesmpla,1000,rud#########,day-month-year,####################")!!
        )
        val licenseResult: LicenseResult? = ArcGISEnvironment.setLicense(licenseKey, licenseExtensions)



//        var portal = Portal("https://portalstg.scad.gov.ae/portal", Portal.Connection.Authenticated)
//
////        var portalUser =  PortalUser(portal,"BAYAAN_APP_USER")
//        // connect to the portal (ArcGIS Online) using the credential
////        val portal = Portal.arcGISOnline(Portal.Connection.Authenticated)
//        lifecycleScope.launch {
//            portal.load().getOrElse { error ->
//                return@launch showError("Error loading portal: ${error.message}")
//            }
//
//            portal.loadStatus.collect { loadStatus ->
//                Log.d("TAG", "license loadStatus: $loadStatus")
//                if (loadStatus == LoadStatus.Loaded) {
//
//                    // fetch LicenseInfo from the portal
//                    val licenseInfo = portal.fetchLicenseInfo().getOrElse { error ->portal
//                        showError("Error fetching licenseInfo: ${error.message}")
//                        return@collect
//                    }
//
//                    // license the app using the license info
//                    val licenseResult = ArcGISEnvironment.setLicense(licenseInfo)
//                    Log.d("TAG", "License: ${licenseResult.toString()}")
//                }
//            }
//        }

    }

    private fun drawDistrictGeometry(){


//        var list = extractList(JSONObject(sketchGeometry.toJson()).getJSONArray("paths"))



        val polygonBuilder = PolygonBuilder(SpatialReference.wgs84()) {
            addPoint(-118.8189, 34.0137)
            addPoint(-118.8067, 34.0215)
            addPoint(-118.7914, 34.0163)
            addPoint(-118.7959, 34.0085)
            addPoint(-118.8085, 34.0035)
        }
        val polygon = polygonBuilder.toGeometry()

        val polygonFillSymbol = SimpleFillSymbol(
            style = SimpleFillSymbolStyle.Solid,
            color=parseColor("#33808080"),
            outline = SimpleLineSymbol(SimpleLineSymbolStyle.Solid, Color.green, 1f)
        )

        var polygonGraphic = Graphic(
            geometry = polygon,
            symbol = polygonFillSymbol
        )

        graphicsOverlay.graphics.add(polygonGraphic)
        mapView.setViewpoint(Viewpoint( 34.0005,-118.8189,179757.5))
    }





    private fun parseColor(colorHexCode: String) : Color{
        return Color(android.graphics.Color.parseColor(colorHexCode))
    }

    private fun addGraphics() {

        // create a graphics overlay and add it to the graphicsOverlays property of the map view
        val graphicsOverlay = GraphicsOverlay()
        mapView.graphicsOverlays.add(graphicsOverlay)

        // create a point geometry with a location and spatial reference
        // Point(latitude, longitude, spatial reference)
        val point = Point(-118.8065, 34.0005, SpatialReference.wgs84())
        mapView.setViewpoint(Viewpoint( 34.0005,-118.8065,179757.5))

        // create a point symbol that is an small red circle
        val simpleMarkerSymbol = SimpleMarkerSymbol(SimpleMarkerSymbolStyle.Circle, Color.red, 10f)

        // create a blue outline symbol and assign it to the outline property of the simple marker symbol
        val blueOutlineSymbol = SimpleLineSymbol(SimpleLineSymbolStyle.Solid, Color.fromRgba(0, 0, 255), 2f)
        simpleMarkerSymbol.outline = blueOutlineSymbol

        // create a graphic with the point geometry and symbol
        val pointGraphic = Graphic(point, simpleMarkerSymbol)

        // add the point graphic to the graphics overlay
        graphicsOverlay.graphics.add(pointGraphic)

    }


    private suspend fun loadHouseholdPopulationLayer(populationLayerUrl: String?) {
        try {
            if (populationLayerUrl == null) return

            clearMapLayers()

            val featureQueryResult: FeatureQueryResult =
                getFeatureQueryResult(populationLayerUrl!!)

            val feature = featureQueryResult.first()

//                    sendMessageToFlutter(outMessageKeyValueApiResponse, HashMap<String, Any>().apply {
//                        this["url"] = populationLayerUrl!!
//                        this["attributes"] =
//                            JSONArray(featureQueryResult.map { v -> v.attributes }.toList()).toString()
//                    })

            if (feature.featureTable == null) {
                Log.d("TAG", "loadHouseholdPopulationLayer: featureTable is null")
            } else {
                val featureLayer: FeatureLayer =
                    FeatureLayer.createWithFeatureTable(feature.featureTable!!)
                householdPopulationLayerAdd(
                    featureLayer = featureLayer, showNonUae = true, showUae = true
                )
            }
        } catch (e: Exception) {
            toast(e.message ?: "Unable to load layer")
            e.printStackTrace()
        }
    }

    private suspend fun loadLayerDistrict(url: String?) {
        try {
            if (url == null) return

            clearMapLayers()
            val layerRenderer = SimpleRenderer(
                SimpleFillSymbol(
                    SimpleFillSymbolStyle.Solid,
                    parseColor("#33808080"),//Color.transparent,
                    SimpleLineSymbol(
                        SimpleLineSymbolStyle.Solid, parseColor("#808080"), 1f
                    )
                )
            )


            val serviceFeatureTable = ServiceFeatureTable(url)

            val queryParameters = QueryParameters().apply {
                whereClause = ("1=1")
            }

            val featureQueryResult: FeatureQueryResult? = serviceFeatureTable.queryFeatures(
                queryParameters, QueryFeatureFields.LoadAll
            ).getOrNull()

            if (featureQueryResult == null) {
                toast("Unable to load map data", "error")
                Log.d("TAG", "loadDistricts: featureQueryResult == null")
            } else {
                val feature = featureQueryResult.firstOrNull()

                val featureTable: FeatureTable? = feature?.featureTable
                if (featureTable == null) {
                    toast("Unable to load map data", "error")
                    Log.d("TAG", "loadDistrict: featureTable is null")
                } else {
                    districtFeatureLayer = FeatureLayer.createWithFeatureTable(featureTable).apply {
                        renderer = layerRenderer
                    }

                    addMapLayer("district", districtFeatureLayer!!)

//                    sendMessageToFlutter(outMessageKeyValueApiResponse,
//                        HashMap<String, Any>().apply {
//                            this["key"] = "district_list"
//                            this["url"] = url
//                            this["attributes"] =
//                                JSONArray(featureQueryResult.map { v -> v.attributes }
//                                    .toList()).toString()
//                        })

                    mapView.onSingleTapConfirmed.collect { tapEvent ->
                        if (!geometryEditor.isStarted.value) {
                            val screenCoordinate = tapEvent.screenCoordinate
                            getSelectedFeatureLayer(screenCoordinate)
                        }
                    }
                }
            }
        } catch (e:Exception){
            e.printStackTrace()
            toast("Unable to load district layer","error")
        }
    }

    private fun householdPopulationLayerAdd(
        featureLayer: FeatureLayer, showNonUae: Boolean, showUae: Boolean
    ) {

        val symbolNonUae = SimpleMarkerSymbol(
            SimpleMarkerSymbolStyle.Circle,
            if (showNonUae) Color(android.graphics.Color.parseColor("#594ede")) else Color.transparent,
            4f
        )
        val symbolUae = SimpleMarkerSymbol(
            SimpleMarkerSymbolStyle.Circle,
            if (showUae) Color(android.graphics.Color.parseColor("#d75e5d")) else Color.transparent,
            4f
        )

        val uniqueValueRenderer = UniqueValueRenderer(
            fieldNames = mutableListOf("BUILDING_NUMBER")
        ).apply {
            uniqueValues.addAll(
                listOf(
//                    UniqueValue(
//                        description = "premise_citizenship",
//                        label = "premise_citizenship",
//                        values = listOf("NON_UAE"),
//                        symbol = symbolNonUae
//                    ),
                    UniqueValue(
                        description = "BUILDING_NUMBER",
                        label = "BUILDING_NUMBER",
                        values = listOf("People"),
                        symbol = symbolUae
                    ),
                )
            )
        }

        featureLayer.renderer = uniqueValueRenderer

        addMapLayer("householdPopulation", featureLayer)
    }


    private var activeMapLayerList: ArrayList<String> = ArrayList()
    private fun addMapLayer(title: String, element: Layer) {
        if (title == "district") {
            activeMapLayerList.add(0, title)
            mapView.map?.operationalLayers?.add(0, element)
        } else {
            activeMapLayerList.add(title)
            mapView.map?.operationalLayers?.add(element)
        }
        lifecycleScope.launch {
            mapView.setViewpointScale(mapView.mapScale.value + 5)
            mapView.requestFocus()
        }
    }




    private lateinit var graphicsOverlay: GraphicsOverlay



    //    private var graphicsOverlay: GraphicsOverlay = GraphicsOverlay()
    private var geometryEditor: GeometryEditor = GeometryEditor()
    private val vertexTool: VertexTool = VertexTool()

    // create a symbol for the point graphic
    private val pointSymbol: SimpleMarkerSymbol by lazy {
        SimpleMarkerSymbol(SimpleMarkerSymbolStyle.Square,
            Color.green,
            20f)
    }

    // create a symbol for a line graphic
    private val lineSymbol: SimpleLineSymbol by lazy {
        SimpleLineSymbol(
            SimpleLineSymbolStyle.Solid,
            Color.red,
            4f
        )
    }

    // create a symbol for the fill graphic
    private val fillSymbol: SimpleFillSymbol by lazy {
        SimpleFillSymbol(
            SimpleFillSymbolStyle.Solid,
            Color.fromRgba(225, 225, 225, 5),
            lineSymbol
        )
    }


    private fun startGeometry() {
        geometryEditor.apply {
            tool = vertexTool

            start(GeometryType.Polygon)
        }
    }

    fun extractList(data: JSONArray): ArrayList<HashMap<String, Double>> {
        if(data.length() == 1){
            return extractList(data[0] as JSONArray)
        } else{
            var list: ArrayList<HashMap<String, Double>> = ArrayList()
            for (i in 0 until data.length() ) {
                list.add(HashMap<String, Double>().apply {
                    this["x"]= (data.get(i) as JSONArray).get(0).toString().toDouble()
                    this["y"]= (data.get(i) as JSONArray).get(1).toString().toDouble()
                })
            }
            return list
        }

    }

    private fun stopGeometry(){

        val sketchGeometry = geometryEditor.geometry.value

        if(sketchGeometry == null){
            Log.d("TAG", "stopGeometry: Error retrieving geometry")
            return
        }

        Log.d("TAG", "stopGeometry: ${sketchGeometry.toJson()}")



        if (!GeometryBuilder.builder(sketchGeometry).isSketchValid) {
            Log.d("TAG", "stopGeometry: Not a valid geometry")
            return
        }

        // stops the editing session
        geometryEditor.stop()

/*
        var list = extractList(JSONObject(sketchGeometry.toJson()).getJSONArray("paths"))

        Log.d("TAG", "path: ${
            JSONObject(sketchGeometry.toJson()).getJSONArray("paths")
        }")
        Log.d("TAG", "list:$list")
        */

        // create a graphic from the sketch editor geometry
        val graphic = Graphic(sketchGeometry).apply {
            // assign a symbol based on geometry type
            symbol = when (sketchGeometry) {
                is Polygon -> fillSymbol
                is Polyline -> lineSymbol
                is Point, is Multipoint -> pointSymbol
                else -> null
            }
        }

        val area: Double =
            GeometryEngine.areaGeodetic(sketchGeometry, AreaUnit.squareMeters, GeodeticCurveType.Geodesic)
        Log.d("TAG", "area0: $area")

        val length: Double =
            GeometryEngine.length(sketchGeometry)
         Log.d("TAG", "length0: $length")

        // add the graphic to the graphics overlay
        graphicsOverlay.graphics.add(graphic)


//        lifecycleScope.launch {
           /* var d = 0.0
            for( i in 0 until list.size-1) {
                var map1:HashMap<String, Double> = list.get(i)
                var map2:HashMap<String, Double> = list.get(i+1)
                  d += measureDistance(map1["x"]!!, map1["y"]!!, map2["x"]!!, map2["y"]!!)
            }
        Log.d("TAG", "distance0:$d")*/
//        }


       var l = JSONObject(sketchGeometry.toJson()).getJSONArray("paths")

        var list :ArrayList<Any> = ArrayList()

        for(i in 0 until l.length()){
            list.add(l.get(i))
        }



        sketchGeometry.toJson()

//        loadLayer("https://arcgisdev.scad.gov.ae/server/rest/services/Hosted/XY_FEATURE_PREMISES_MOCK_DATA_G_DEV_WFL1/FeatureServer/4",null, sketchGeometry)
    }

    fun logErr(log: String) {
        Log.d("TAG", "logErr: $log")
    }

    private fun addGraphics(  x:Double,   y:Double) {

        // create a graphics overlay and add it to the graphicsOverlays property of the map view
        val graphicsOverlay = GraphicsOverlay()
        mapView.graphicsOverlays.add(graphicsOverlay)

        // create a point geometry with a location and spatial reference
        // Point(latitude, longitude, spatial reference)
        val point = Point(x, y, SpatialReference.wgs84())

        // create a point symbol that is an small red circle
        val simpleMarkerSymbol = SimpleMarkerSymbol(SimpleMarkerSymbolStyle.Circle, Color.green, 10f)

        // create a blue outline symbol and assign it to the outline property of the simple marker symbol
        val blueOutlineSymbol = SimpleLineSymbol(SimpleLineSymbolStyle.Solid, Color.fromRgba(0, 0, 255), 2f)
        simpleMarkerSymbol.outline = blueOutlineSymbol

        // create a graphic with the point geometry and symbol
        val pointGraphic = Graphic(point, simpleMarkerSymbol)

        // add the point graphic to the graphics overlay
        graphicsOverlay.graphics.add(pointGraphic)

    }




    private fun loadLayer(url: String, layerRenderer: Renderer?, geometryParam: Geometry?) {
        lifecycleScope.launch {

            var featureTable:FeatureTable? = null
            try {

                val serviceFeatureTable = ServiceFeatureTable(url)

                val queryParameters = QueryParameters().apply {
                    whereClause = ("1=1")
//                    if (geometryParam != null)
                        geometry = geometryParam
                }

                val featureQueryResult = serviceFeatureTable.queryFeatures(
                    queryParameters, QueryFeatureFields.LoadAll
                ).getOrThrow()

                val feature = featureQueryResult.firstOrNull()

                Log.d("TAG", "url:$url")
                Log.d(
                    "TAG",
                    "attributes:${JSONArray(featureQueryResult.map { v -> v.attributes }.toList())}"
                )

                featureTable= feature?.featureTable
            } catch (e: Throwable) {
                e.printStackTrace()
            }

//            val featureTable: FeatureTable? = query(url)

            if (featureTable == null) {
                Log.d("TAG", "loadPopulationOverView: featureTable is null")
            } else {

                lifecycleScope.launch {
                    featureTable.loadStatus.collect { loadStatus ->
                        println("------------------")
                        println("status:${LoadStatus.Loaded}")
                        if (loadStatus == LoadStatus.Loaded) {
// get the center point of the image service raster
//                    val extentEnvelope: Envelope? = imageLayer.mapServiceInfo?.fullExtent
//                    // set the viewpoint of the map to the envelope
//                    if(extentEnvelope == null){
//                        println("Error retrieving the ArcGISImageServiceInfo")
//                    } else {
//                        println("setViewpointGeometry")
////                        mapView.setViewpointGeometry(extentEnvelope)
//                    }
                        } else if (loadStatus is LoadStatus.FailedToLoad) {
                            println("${loadStatus.error.message}")
                            loadStatus.error.printStackTrace()
                        }
                    }
                }

//                val textSymbolSmallCities = TextSymbol().apply {
//                    color = Color.red //fromRgba(190, 190, 190)
//                    fontFamily = "Arial"
//                    fontWeight = FontWeight.Bold
//                    size = 16f
//                }
//
//                val arcadeExpressionSmall = ArcadeLabelExpression("return \$feature.name;")
//
//                val labelDefSmall = LabelDefinition(arcadeExpressionSmall, textSymbolSmallCities).apply {
//                    placement = LabelingPlacement.PointBelowCenter
//                }


                val layerRenderer1 = SimpleRenderer(
                    TextSymbol().apply {
                        color = Color.red
                        size = 16f
//                        text =
                    }
                )

                val layerRenderer2 = SimpleRenderer(
                    SimpleFillSymbol(
                        SimpleFillSymbolStyle.Solid,
                        Color(android.graphics.Color.parseColor("#33808080")),//Color.transparent,
                        SimpleLineSymbol(
                            SimpleLineSymbolStyle.Solid,
                            Color(android.graphics.Color.parseColor("#808080")),
                            1f
                        )
                    )
                )


                    val symbolNonUae = SimpleMarkerSymbol(
                    SimpleMarkerSymbolStyle.Circle,
                     Color(android.graphics.Color.parseColor("#594ede")),
                    4f
                )
                val symbolUae = SimpleMarkerSymbol(
                    SimpleMarkerSymbolStyle.Circle,
                    Color(android.graphics.Color.parseColor("#d75e5d")) ,
                    4f
                )
                val uniqueValueRenderer = UniqueValueRenderer(
                    fieldNames = mutableListOf("premise_citizenship")
                ).apply {
                    uniqueValues.addAll(
                        listOf(
                            UniqueValue(
                                description = "premise_citizenship",
                                label = "premise_citizenship",
                                values = listOf("NON_UAE"),
                                symbol = symbolNonUae
                            ),
                            UniqueValue(
                                description = "premise_citizenship",
                                label = "premise_citizenship",
                                values = listOf("UAE"),
                                symbol = symbolUae
                            ),
                        )
                    )
                }
                val featureLayer: FeatureLayer =
                    FeatureLayer.createWithFeatureTable(featureTable).apply {
//                        renderer = layerRenderer
                    }

                val layerRenderer3 = SimpleRenderer(
                    SimpleMarkerSymbol(
                        SimpleMarkerSymbolStyle.Circle,
                        Color(android.graphics.Color.parseColor("#594ede")),
                        4f
                    )
                )

//                featureLayer.labelDefinitions.addAll(
//                    listOf(labelDefSmall)
//                )
//                featureLayer.labelsEnabled = true

                featureLayer.renderer = layerRenderer3
                setFeatureLayer(featureLayer)
                mapView.setViewpoint(Viewpoint(24.484285, 54.362872, 100000.0))
            }
        }
    }

    private fun setFeatureLayer(featureLayer: FeatureLayer) {
        mapView.apply {
//            map?.operationalLayers?.clear()
            map?.operationalLayers?.add(featureLayer)

            selectionProperties.color = Color.green
            // set an on touch listener on the map view
            lifecycleScope.launch {
                onSingleTapConfirmed.collect { tapEvent ->
                    // get the tapped coordinate
                    val screenCoordinate = tapEvent.screenCoordinate
                    getSelectedFeatureLayer(screenCoordinate)
                }
            }
        }
    }

    private suspend fun getSelectedFeatureLayer(screenCoordinate: ScreenCoordinate) {
        try { // clear the previous selection
            districtFeatureLayer?.clearSelection()
            // set a tolerance for accuracy of returned selections from point tapped
            val tolerance = 0.0
            // create a IdentifyLayerResult using the screen coordinate
            val identifyLayerResult =
                mapView.identifyLayer(
                    districtFeatureLayer!!,
                    screenCoordinate,
                    tolerance,
                    false,
                    -1
                )
            // handle the result's onSuccess and onFailure
            identifyLayerResult.apply {
                onSuccess { identifyLayerResult ->
                    // get the elements in the selection that are features
                    val features = identifyLayerResult.geoElements.filterIsInstance<Feature>()
                    // add the features to the current feature layer selection
                    districtFeatureLayer!!.selectFeatures(features)
                    mapView.setViewpointScale(mapView.mapScale.value + 0.0000000000000001)

                }
                onFailure {
                    it.printStackTrace()

//                Snackbar.make(mapView, "Select feature failed: " + it.message, Snackbar.LENGTH_SHORT).show()
                }
            }
        } catch(e:Exception){
            Log.d("TAG", "getSelectedFeatureLayer: ")
        }
    }

    private suspend fun query(url: String): FeatureTable? {
        try {

            val serviceFeatureTable = ServiceFeatureTable(url)

            val queryParameters = QueryParameters().apply {
                whereClause = ("1=1")
            }

            val featureQueryResult: FeatureQueryResult = serviceFeatureTable.queryFeatures(
                queryParameters, QueryFeatureFields.LoadAll
            ).getOrThrow()

            val feature = featureQueryResult.firstOrNull()

            Log.d("TAG", "url:$url")
            Log.d(
                "TAG",
                "attributes:${JSONArray(featureQueryResult.map { v -> v.attributes }.toList())}"
            )

            return feature?.featureTable
        } catch (e: Throwable) {
            e.printStackTrace()
            return null
        }
    }

    @Throws(Exception::class)
    private suspend fun getFeatureQueryResult(
        url: String,
        whereCondition: String = "1=1"
    ): FeatureQueryResult {

        val serviceFeatureTable = ServiceFeatureTable(url)

        val queryParameters = QueryParameters().apply {
            whereClause = (whereCondition)
        }

        return serviceFeatureTable.queryFeatures(
            queryParameters, QueryFeatureFields.LoadAll
        ).getOrThrow()
    }


    private fun toast(message: String, messageType:String = "error") {
        Log.d("TAG", "toast: $message")
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun clearMapLayers() {
        if (mapView.map?.operationalLayers?.isNotEmpty() == true) {
            val layer = mapView.map?.operationalLayers?.get(0)
            mapView.map?.operationalLayers?.clear()

            mapView.map?.operationalLayers!!.add(layer!!)
        }
    }
}

