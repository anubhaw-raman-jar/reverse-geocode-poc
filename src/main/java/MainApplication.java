import models.LocationRequest;
import models.LocationResponse;
import services.ReverseGeocodeService;
import services.impl.ReverseGeocodeServiceImpl;

import java.util.List;

public class MainApplication {
    static void main(String[] args) {
        ReverseGeocodeService reverseGeocodeService;
        try {
            reverseGeocodeService = new ReverseGeocodeServiceImpl();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        List<double[]> testCases = List.of(
                new double[]{12.9716, 77.5946},  // Bangalore
                new double[]{28.6139, 77.2090},  // Delhi
                new double[]{19.0760, 72.8777},  // Mumbai
                new double[]{13.0827, 80.2707},  // Chennai
                new double[]{22.5726, 88.3639},  // Kolkata
                new double[]{17.3850, 78.4867},  // Hyderabad
                new double[]{23.0225, 72.5714},  // Ahmedabad
                new double[]{18.5204, 73.8567},  // Pune
                new double[]{26.9124, 75.7873},  // Jaipur
                new double[]{12.2958, 76.6394},  // Mysore
                new double[]{15.3173, 75.7139},  // Dharwad
                new double[]{11.0168, 76.9558},  // Coimbatore
                new double[]{21.1458, 79.0882},  // Nagpur
                new double[]{25.3176, 82.9739},  // Varanasi
                new double[]{26.8467, 80.9462},  // Lucknow
                new double[]{30.7333, 76.7794},  // Chandigarh
                new double[]{23.2599, 77.4126},  // Bhopal
                new double[]{20.2961, 85.8245},  // Bhubaneswar
                new double[]{8.5241,  76.9366},  // Thiruvananthapuram
                new double[]{11.6643, 78.1460},  // Salem
                new double[]{15.8497, 74.4977},  // Belgaum
                new double[]{16.2160, 77.3566},  // Kurnool
                new double[]{24.5854, 73.7125},  // Udaipur
                new double[]{27.1767, 78.0081},  // Agra
                new double[]{31.1048, 77.1734},  // Shimla
                new double[]{25.0961, 85.3131},  // Patna
                new double[]{29.9457, 78.1642},  // Haridwar
                new double[]{9.9252,  78.1198},  // Madurai
                new double[]{23.1765, 75.7885},  // Ujjain
                new double[]{14.4426, 75.9359}   // Davangere
        );

        System.out.printf("%-25s %-25s %-30s %-15s%n", "Coordinates", "City", "State", "Country");
        System.out.println("-".repeat(100));

        for (double[] tc : testCases) {
            LocationRequest req = new LocationRequest(tc[1], tc[0]);
            LocationResponse res = null;
            try {
                res = reverseGeocodeService.reverseGeocodeIndia(req);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            String coords = tc[0] + ", " + tc[1];
            if (res != null) {
                System.out.printf("%-25s %-25s %-30s %-15s%n",
                        coords, res.getCity(), res.getState(), res.getCountry());
            } else {
                System.out.printf("%-25s NO MATCH FOUND%n", coords);
            }
        }
    }
}
