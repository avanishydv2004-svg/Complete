package com.petadopt.petadoption.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.petadopt.petadoption.entity.Pet;
import com.petadopt.petadoption.entity.Product;
import com.petadopt.petadoption.entity.User;
import com.petadopt.petadoption.enums.Role;
import com.petadopt.petadoption.repository.PetRepository;
import com.petadopt.petadoption.repository.ProductRepository;
import com.petadopt.petadoption.repository.UserRepository;

// App start hote hi shuru ka data database me daal deta hai (sirf tab, jab table khali ho)
@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PetRepository petRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository,
                      PetRepository petRepository,
                      ProductRepository productRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.petRepository = petRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Users
        createUserIfMissing("Avanish Yadav", "avanish@petadopt.com", "9000000001",
                "PetAdopt Main Center, Mumbai", "avanish123", Role.ADMIN);

        createUserIfMissing("Sachin Yadav", "sachin@petadopt.com", "9000000002",
                "Mumbai, Maharashtra", "sachin123", Role.USER);

        // Pets
        if (petRepository.count() == 0) {

            savePet(100001L, "Buddy", "Dog", "Labrador", "2 years", "Male",
                    "https://images.unsplash.com/photo-1552053831-71594a27632d?w=400",
                    "Buddy is a friendly and energetic Labrador who loves to play fetch and go on long walks.",
                    "Mumbai Shelter", 1500, 4, true);

            savePet(100002L, "Whiskers", "Cat", "Persian", "1 year", "Female",
                    "https://images.unsplash.com/photo-1533738363-b7f9aef128ce?w=400",
                    "Whiskers is a calm and affectionate Persian cat who loves to cuddle.",
                    "Delhi Shelter", 1200, 3, true);

            savePet(100003L, "Rocky", "Dog", "German Shepherd", "3 years", "Male",
                    "https://images.unsplash.com/photo-1553882809-a4f57e59501d?w=400",
                    "Rocky is a loyal and protective German Shepherd, great with families.",
                    "Pune Shelter", 2000, 2, true);

            savePet(100004L, "Milo", "Cat", "Siamese", "6 months", "Male",
                    "https://images.unsplash.com/photo-1592194996308-7b43878e84a6?w=400",
                    "Milo is a playful kitten full of energy, perfect for an active household.",
                    "Bangalore Shelter", 1000, 5, false);

            savePet(100005L, "Coco", "Rabbit", "Dutch Rabbit", "8 months", "Female",
                    "https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?w=400",
                    "Coco is a gentle rabbit who loves fresh veggies and quiet cuddle time.",
                    "Mumbai Shelter", 800, 6, false);

            savePet(100006L, "Max", "Dog", "Beagle", "1.5 years", "Male",
                    "https://images.unsplash.com/photo-1505628346881-b72b27e84530?w=400",
                    "Max is a curious and sociable Beagle who gets along well with kids.",
                    "Chennai Shelter", 1400, 3, true);

            savePet(100007L, "Rio", "Bird", "Budgerigar", "5 months", "Male",
                    "https://images.unsplash.com/photo-1552728089-57bdde30beb3?w=400",
                    "Rio is a colorful and chatty budgie who loves to sing throughout the day.",
                    "Mumbai Shelter", 500, 8, true);

            savePet(100008L, "Sunny", "Bird", "Cockatiel", "1 year", "Female",
                    "https://images.unsplash.com/photo-1544923246-77307dd654cb?w=400",
                    "Sunny is a friendly cockatiel that enjoys whistling tunes and sitting on your shoulder.",
                    "Pune Shelter", 700, 5, true);

            savePet(100009L, "Nibbles", "Hamster", "Syrian Hamster", "4 months", "Male",
                    "https://images.unsplash.com/photo-1425082661705-1834bfd09dca?w=400",
                    "Nibbles is a tiny, energetic hamster who loves running on his wheel at night.",
                    "Delhi Shelter", 400, 10, false);

            savePet(100010L, "Bubbles", "Fish", "Goldfish", "3 months", "Female",
                    "https://images.unsplash.com/photo-1524704796725-9fc3044a58b2?w=400",
                    "Bubbles is a bright orange goldfish, calm and easy to care for, perfect first pet.",
                    "Bangalore Shelter", 200, 10, false);
        }

        // Products
        if (productRepository.count() == 0) {

            saveProduct(200001L, "Premium Dog Food (5kg)", "Food", "PawFresh", 850,
                    "https://images.unsplash.com/photo-1568640347023-a616a30bc3bd?w=400",
                    "High-protein dry dog food packed with essential nutrients for all breeds.", 10);

            saveProduct(200002L, "Cat Scratching Post", "Accessory", "FelineCo", 1200,
                    "https://images.unsplash.com/photo-1576201836106-db1758fd1c97?w=400",
                    "Sturdy sisal-rope scratching post to keep your cat's claws healthy and furniture safe.", 6);

            saveProduct(200003L, "Dog Chew Toy Set", "Toy", "PlayPaws", 450,
                    "https://images.unsplash.com/photo-1591946614720-90a587da4a36?w=400",
                    "Set of 3 durable chew toys for teething and playtime, safe non-toxic rubber.", 10);

            saveProduct(200004L, "Pet Grooming Kit", "Grooming", "CleanPet", 699,
                    "https://images.unsplash.com/photo-1601758228041-f3b2795255f1?w=400",
                    "All-in-one grooming kit with brush, nail clipper, and comb for dogs and cats.", 8);

            saveProduct(200005L, "Adjustable Pet Collar", "Accessory", "WalkEasy", 350,
                    "https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?w=400",
                    "Comfortable, adjustable nylon collar suitable for small to medium pets.", 10);

            saveProduct(200006L, "Bird Cage (Medium)", "Housing", "SkyNest", 1800,
                    "https://images.unsplash.com/photo-1520808663317-647b476a81b9?w=400",
                    "Spacious medium-size cage with feeder trays, perfect for budgies and cockatiels.", 4);
        }
    }

    private void createUserIfMissing(String username, String email, String mobile,
                                     String address, String rawPassword, Role role) {

        if (userRepository.existsByUsername(username)) {
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setMobile(mobile);
        user.setAddress(address);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);

        userRepository.save(user);
    }

    private void savePet(Long id, String name, String type, String breed, String age,
                         String gender, String image, String description,
                         String location, int fee, int stock, boolean vaccinated) {

        Pet pet = new Pet();
        pet.setId(id);
        pet.setName(name);
        pet.setType(type);
        pet.setBreed(breed);
        pet.setAge(age);
        pet.setGender(gender);
        pet.setImage(image);
        pet.setDescription(description);
        pet.setLocation(location);
        pet.setFee(fee);
        pet.setStock(stock);
        pet.setStatus("Available");
        pet.setVaccinated(vaccinated);

        petRepository.save(pet);
    }

    private void saveProduct(Long id, String name, String category, String brand, int fee,
                             String image, String description, int stock) {

        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setCategory(category);
        product.setBrand(brand);
        product.setFee(fee);
        product.setImage(image);
        product.setDescription(description);
        product.setStock(stock);
        product.setStatus("Available");

        productRepository.save(product);
    }
}