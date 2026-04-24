package services.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import constants.ReverseGeocodeConstants;
import helpers.ReverseGeocodeHelper;
import models.LocationRequest;
import models.LocationResponse;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.index.strtree.STRtree;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import services.ReverseGeocodeService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class ReverseGeocodeServiceImpl implements ReverseGeocodeService {

    private final ObjectMapper objectMapper;
    private final STRtree spatialIndex;
    private final ReverseGeocodeHelper reverseGeocodeHelper;

    /**
     * Initialize the service by loading the GeoJSON file and building the spatial index.
     * This is done at initialization so that each geocoding request is fast.
     *
     * @throws Exception file reading and geometry parsing can fail
     */
    public ReverseGeocodeServiceImpl() throws Exception {
        this.objectMapper = new ObjectMapper();
        this.reverseGeocodeHelper = new ReverseGeocodeHelper();

        // not thread-safe, so creating locally
        GeoJsonReader geoJsonReader = new GeoJsonReader();

        // read the entire GeoJSON file from disk
        String geoJsonFile = Files.readString(Path.of(ReverseGeocodeConstants.FILEPATH));

        // parse the JSON and extract the list of district features (~700 districts)
        JsonNode features = objectMapper.readTree(geoJsonFile).get(ReverseGeocodeConstants.FEATURES);

        // build spatial index for building each district's bounding box (min/max lat, long) into the tree for fast candidate-lookup
        this.spatialIndex = new STRtree();
        for (JsonNode feature : features) {
            // convert geometry JSON node into JTS Geometry object
            Geometry geometry = geoJsonReader.read(objectMapper.writeValueAsString(feature.get(ReverseGeocodeConstants.GEOMETRY)));

            // insert the district's bounding box into tree, with its features as its value
            spatialIndex.insert(geometry.getEnvelopeInternal(), feature);
        }
    }

    /**
     * find the city, state info for a given coordinate within India using a 2-phase lookup
     * Phase-1: bounding box query on the spatial index to get a small set of candidates
     * Phase-2: precise polygon check on each candidate to find the exact match
     *
     * @param req
     * @return
     * @throws Exception
     */
    public LocationResponse reverseGeocodeIndia(LocationRequest req) throws Exception {
        // return null if either of the candidates is missing
        if (req.latitude() == null || req.longitude() == null) return null;

        // create GeoJsonReader and GeometryFactory objects locally since they are not thread-safe
        GeoJsonReader geoJsonReader = new GeoJsonReader();
        GeometryFactory geometryFactory = new GeometryFactory();

        // create JTS point for request coordinates
        Point point = geometryFactory.createPoint(new Coordinate(req.longitude(), req.latitude()));

        // Phase-1: query the spatial index to get the candidate districts (cities) whose bounding boxes contain the point
        @SuppressWarnings("unchecked")
        List<JsonNode> candidates = spatialIndex.query(point.getEnvelopeInternal());

        // Phase-2: run a precise polygon check on each candidate
        for (JsonNode feature : candidates) {

            // convert geometry node of candidate into JTS Geometry object
            JsonNode geometryNode = feature.get(ReverseGeocodeConstants.GEOMETRY);
            String geometryJson = objectMapper.writeValueAsString(geometryNode);
            Geometry geometry = geoJsonReader.read(geometryJson);

            // check if point is inside or on the boundary of the current district (city) polygon
            if (geometry.covers(point)) {
                // if present, build the response object using properties of the matched district
                JsonNode properties = feature.get(ReverseGeocodeConstants.PROPERTIES);
                LocationResponse locationResponse = new LocationResponse();
                locationResponse.setCity(reverseGeocodeHelper.getTextOrNull(properties, ReverseGeocodeConstants.CITY_PROPERTY_FIELD));
                locationResponse.setState(reverseGeocodeHelper.getTextOrNull(properties, ReverseGeocodeConstants.STATE_PROPERTY_FIELD));
                locationResponse.setCountry("India");

                return locationResponse;
            }
        }

        // return null if no district matched
        return null;
    }
}
