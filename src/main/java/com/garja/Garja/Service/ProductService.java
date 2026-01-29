package com.garja.Garja.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.garja.Garja.DTO.requests.ProductRequests;
import com.garja.Garja.DTO.response.ProductResponse;
import com.garja.Garja.Exception.CustomException;
import com.garja.Garja.Model.Product;
import com.garja.Garja.Model.User;
import com.garja.Garja.Repo.ProductRepo;
import com.garja.Garja.Repo.UserRepo;

@Service
public class ProductService {

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private CloudinaryService cloudinaryService;


    public ProductResponse addProduct(ProductRequests productRequests, String email) throws IOException {
        User user = this.userRepo.findByEmail(email).orElseThrow();

        Product products = new Product();
        LocalDateTime now = LocalDateTime.now();

        products.setProductName(productRequests.getProductName());
        products.setPrice(productRequests.getPrice());
        products.setQuantity(productRequests.getQuantity());
        products.setDescription(productRequests.getDescription());
        // products.setXS(productRequests.getXS());
        // products.setM(productRequests.getM());
        // products.setActive(products.isActive());
        products.setIsActive(productRequests.getIsActive());
        products.setOriginalPrice(productRequests.getOriginalPrice());
        products.setDiscount(productRequests.getDiscount());

        // products.setL(productRequests.getL());
        // products.setXL(productRequests.getXL());
        // products.setXXL(productRequests.getXXL());
        products.setCategory(productRequests.getCategory());
if (productRequests.getImage() != null && !productRequests.getImage().isEmpty()) {
            Map uploadResult = cloudinaryService.upload(productRequests.getImage());
            products.setImageUrl(uploadResult.get("secure_url").toString());
            products.setImagePublicId(uploadResult.get("public_id").toString());
        }
        if (productRequests.getImage2() != null && !productRequests.getImage2().isEmpty()) {
            Map uploadResult = cloudinaryService.upload(productRequests.getImage2());
            products.setImageUrl2(uploadResult.get("secure_url").toString());
            products.setImagePublicId2(uploadResult.get("public_id").toString());
        }
        if (productRequests.getImage3() != null && !productRequests.getImage3().isEmpty()) {
            Map uploadResult = cloudinaryService.upload(productRequests.getImage3());
            products.setImageUrl3(uploadResult.get("secure_url").toString());
            products.setImagePublicId3(uploadResult.get("public_id").toString());
        }
        if (productRequests.getImage4() != null && !productRequests.getImage4().isEmpty()) {
            Map uploadResult = cloudinaryService.upload(productRequests.getImage4());
            products.setImageUrl4(uploadResult.get("secure_url").toString());
            products.setImagePublicId4(uploadResult.get("public_id").toString());
        }
        if (productRequests.getImage5() != null && !productRequests.getImage5().isEmpty()) {
            Map uploadResult = cloudinaryService.upload(productRequests.getImage5());
            products.setImageUrl5(uploadResult.get("secure_url").toString());
            products.setImagePublicId5(uploadResult.get("public_id").toString());
        }
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String date = now.format(dateFormatter);
        products.setDate(date);

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String time = now.format(timeFormatter);

        products.setTime(time);
        productRepo.save(products);

        return new ProductResponse(products.getId(), "Product Added Successfully", products.getProductName());

    }


public ProductResponse updateProduct(int productId, ProductRequests request, String email) throws IOException {
        User user = this.userRepo.findByEmail(email).orElseThrow();

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found with id " + productId));

        product.setProductName(request.getProductName());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setIsActive(request.getIsActive());
        product.setDescription(request.getDescription());
        // product.setXS(request.getXS());
        // product.setM(request.getM());
        // product.setL(request.getL());
        // product.setXL(request.getXL());
        // product.setXXL(request.getXXL());
        product.setCategory(request.getCategory());
        product.setDate(request.getDate());
        product.setTime(request.getTime());
        product.setDiscount(request.getDiscount());
        product.setOriginalPrice(request.getOriginalPrice());


        if (request.getImage() != null && !request.getImage().isEmpty()) {
            if (product.getImagePublicId() != null) {
                cloudinaryService.delete(product.getImagePublicId());
            }

            Map uploadResult = cloudinaryService.upload(request.getImage());
            product.setImageUrl(uploadResult.get("secure_url").toString());
            product.setImagePublicId(uploadResult.get("public_id").toString());
        }
        if (request.getImage2() != null && !request.getImage2().isEmpty()) {
            if (product.getImagePublicId2() != null) {
                cloudinaryService.delete(product.getImagePublicId2());
            }

            Map uploadResult = cloudinaryService.upload(request.getImage2());
            product.setImageUrl2(uploadResult.get("secure_url").toString());
            product.setImagePublicId2(uploadResult.get("public_id").toString());
        }
        if (request.getImage3() != null && !request.getImage3().isEmpty()) {
            if (product.getImagePublicId3() != null) {
                cloudinaryService.delete(product.getImagePublicId3());
            }

            Map uploadResult = cloudinaryService.upload(request.getImage3());
            product.setImageUrl3(uploadResult.get("secure_url").toString());
            product.setImagePublicId3(uploadResult.get("public_id").toString());
        }
        if (request.getImage4() != null && !request.getImage4().isEmpty()) {
            if (product.getImagePublicId4() != null) {
                cloudinaryService.delete(product.getImagePublicId4());
            }

            Map uploadResult = cloudinaryService.upload(request.getImage4());
            product.setImageUrl4(uploadResult.get("secure_url").toString());
            product.setImagePublicId4(uploadResult.get("public_id").toString());
        }
        if (request.getImage5() != null && !request.getImage5().isEmpty()) {
            if (product.getImagePublicId5() != null) {
                cloudinaryService.delete(product.getImagePublicId5());
            }

            Map uploadResult = cloudinaryService.upload(request.getImage5());
            product.setImageUrl5(uploadResult.get("secure_url").toString());
            product.setImagePublicId5(uploadResult.get("public_id").toString());
        }

        productRepo.save(product);

        return new ProductResponse(
                product.getId(),
                product.getProductName(),
                "Product updated successfully!"
        );
    }



    public ProductResponse deleteProduct(int id, String email) throws IOException {
        User user = this.userRepo.findByEmail(email).orElseThrow();

        if (!productRepo.existsById(id)) {
            return new ProductResponse(id, null, "Product not found!");
        }

        Product product = productRepo.getReferenceById(id);

        if (product.getImagePublicId() != null && !product.getImagePublicId().isEmpty()) {
            cloudinaryService.delete(product.getImagePublicId());
        }
        if (product.getImagePublicId2() != null && !product.getImagePublicId2().isEmpty()) {
            cloudinaryService.delete(product.getImagePublicId2());
        }
        if (product.getImagePublicId3() != null && !product.getImagePublicId3().isEmpty()) {
            cloudinaryService.delete(product.getImagePublicId3());
        }
        if (product.getImagePublicId4() != null && !product.getImagePublicId4().isEmpty()) {
            cloudinaryService.delete(product.getImagePublicId4());
        }
        if (product.getImagePublicId5() != null && !product.getImagePublicId5().isEmpty()) {
            cloudinaryService.delete(product.getImagePublicId5());
        }

        productRepo.delete(product);
        return new ProductResponse(id, product.getProductName(), "Product deleted successfully!");
    }


    
    public List<Product> getAllProducts() {
        // User user = this.userRepo.findByEmail(email);

        return productRepo.findAll();
    }

    public List<Product> getProductsByCategory(String category) {
        // User user = this.userRepo.findByEmail(email);

        return productRepo.findAll().stream().filter(product -> product.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    public List<Product> getLatestProducts() {
        // User user = this.userRepo.findByEmail(email);

        return productRepo.findTop4ByOrderByDateDescTimeDesc();
    }

    public Product getByIdProductId(int id){
        return this.productRepo.findById(id).orElseThrow(()->new CustomException("Product not found with that Id"+id));
    }


    

}
