package com.Scalable.E_Commerce.Platform.User.Service.service.impl;

import com.Scalable.E_Commerce.Platform.User.Service.dto.ProductDTO;
import com.Scalable.E_Commerce.Platform.User.Service.dto.UserProductDTO;
import com.Scalable.E_Commerce.Platform.User.Service.dto.UsersDTO;
import com.Scalable.E_Commerce.Platform.User.Service.entity.Users;
import com.Scalable.E_Commerce.Platform.User.Service.repository.UserRepository;
import com.Scalable.E_Commerce.Platform.User.Service.service.UserService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;
//    Property inject for rest template
//    private RestTemplate restTemplate;
    private WebClient webClient;

//    private APIClient apiClient;
    @Override
    public UsersDTO addUser(UsersDTO usersDTO) {

           Users users = new Users();
           users.setId(usersDTO.getId());
           users.setUserName(usersDTO.getUserName());
           users.setProductCode(usersDTO.getProductCode());

                Users users1 = userRepository.save(users);

                UsersDTO usersDTO1 = new UsersDTO(
                        users1.getId(),
                        usersDTO.getUserName(),
                        usersDTO.getProductCode()

       );

    return usersDTO1;
    }
    @Retry(name = "PRODUCT-CATALOG-SERVICE",fallbackMethod = "getDefaultProduct")
    @CircuitBreaker(name = "PRODUCT-CATALOG-SERVICE",fallbackMethod = "getDefaultProduct")

    @Override
    public UserProductDTO getUserProduct(Integer id ) {
        System.out.println("Calling PRODUCT-CATALOG-SERVICE");

        Users user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        UsersDTO usersDTO1 = new UsersDTO(
                user.getId(),
                user.getUserName(),
                user.getProductCode()
        );

//        Call another microservice using rest template
// ResponseEntity<ProductDTO> responseEntity = restTemplate.getForEntity("http://localhost:8081/api/product/getProduct/" + usersDTO1.getProductCode(), ProductDTO.class);

//        Call another microservice using webClient
        ProductDTO productDTO =   webClient.get().uri("http://localhost:8081/api/product/getProduct/" + usersDTO1.getProductCode()).retrieve().bodyToMono(ProductDTO.class).block();

//Using feign client
//        ProductDTO productDTO = apiClient.getProduct(usersDTO1.getProductCode());


UserProductDTO userProductDTO = new UserProductDTO();
userProductDTO.setProduct(productDTO);
userProductDTO.setUser(usersDTO1);



return userProductDTO;
    }



    public UserProductDTO getDefaultProduct(Integer id, Exception ex) {

        Users user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        UsersDTO usersDTO = new UsersDTO(
                user.getId(),
                user.getUserName(),
                user.getProductCode()
        );

        ProductDTO productDTO = new ProductDTO();
        productDTO.setId(1);
        productDTO.setProductName("Default");

        UserProductDTO userProductDTO = new UserProductDTO();
        userProductDTO.setUser(usersDTO);
        userProductDTO.setProduct(productDTO);

        return userProductDTO;
    }

}
