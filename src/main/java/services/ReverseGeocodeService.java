package services;

import models.LocationRequest;
import models.LocationResponse;

public interface ReverseGeocodeService {
    LocationResponse reverseGeocodeIndia(LocationRequest req) throws Exception;
}
