import helpers.MainHelper;
import services.ReverseGeocodeService;
import services.impl.ReverseGeocodeServiceImpl;

public class MainApplication {
    static void main(String[] args) {
        ReverseGeocodeService reverseGeocodeService;
        try {
            reverseGeocodeService = new ReverseGeocodeServiceImpl();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        MainHelper.runTestCases(reverseGeocodeService);
    }
}
