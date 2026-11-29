package com.finalexample.demo.configuration;

import com.finalexample.demo.model.entity.Car;
import com.finalexample.demo.model.entity.CarListing;
import com.finalexample.demo.repository.CarListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
@RequiredArgsConstructor
public class DemoDataLoader implements CommandLineRunner {

    private final CarListingRepository carListingRepository;

    @Value("${app.image.upload.path}")
    private String uploadPath;

    @Override
    public void run(String... args) throws IOException {
        if (carListingRepository.count() > 0) {
            return;
        }

        createListing("Toyota Camry Hybrid - Comfort and efficiency",
                "Toyota", "Camry Hybrid", 2025, "Hybrid", 225, "55",
                "Brand new hybrid sedan with very low fuel consumption, spacious interior and modern safety systems.",
                "toyota.jpg");

        createListing("BMW 320d M Sport - Premium comfort",
                "BMW", "320d", 2021, "Diesel", 190, "70",
                "Modern sedan with automatic transmission, sporty handling and low fuel consumption.",
                "bmw-320d.jpg");

        createListing("Renault Captur - Compact SUV",
                "Renault", "Captur", 2018, "Petrol", 90, "30",
                "Small SUV with a high driving position, easy to park and economical in the city.",
                "renault-captur.jpg");
    }

    private void createListing(String title, String brand, String model, int year, String fuelType, double power,
            String price, String description, String imageName) throws IOException {
        Car car = new Car();
        car.setBrand(brand);
        car.setModel(model);
        car.setYear(year);
        car.setFuelType(fuelType);
        car.setPower(power);

        CarListing listing = new CarListing();
        listing.setTitle(title);
        listing.setPrice(new BigDecimal(price));
        listing.setDescription(description);
        listing.setCar(car);

        CarListing saved = carListingRepository.save(listing);

        Path folder = Paths.get(uploadPath, String.valueOf(saved.getId()));
        Files.createDirectories(folder);

        try (InputStream image = new ClassPathResource("demo-images/" + imageName).getInputStream()) {
            Files.copy(image, folder.resolve(imageName), StandardCopyOption.REPLACE_EXISTING);
        }

        saved.setImageName(imageName);
        carListingRepository.save(saved);
    }
}
