package pl.edu.pk.demo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.edu.pk.demo.dto.ProductRequest;
import pl.edu.pk.demo.dto.ProductResponse;
import pl.edu.pk.demo.exception.ResourceNotFoundException;
import pl.edu.pk.demo.messaging.ProductMessagePublisher;
import pl.edu.pk.demo.model.Product;
import pl.edu.pk.demo.repository.ProductRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMessagePublisher messagePublisher;

    @InjectMocks
    private ProductService productService;

    private Product sampleProduct;

    @BeforeEach
    void setUp() {
        sampleProduct = new Product("Laptop", 2999.99, "Laptop gamingowy");
        sampleProduct.setId(1L);
    }

    @Test
    void getProductById_shouldReturnProduct_whenProductExists() {
        
        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));

        ProductResponse response = productService.getProductById(1L);
        
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Laptop", response.getName());
        assertEquals(2999.99, response.getPrice());
        assertEquals("Laptop gamingowy", response.getDescription());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void createProduct_shouldSaveAndReturnProduct_whenDataIsValid() {
        
        ProductRequest request = new ProductRequest();
        request.setName("Klawiatura");
        request.setPrice(199.99);
        request.setDescription("Klawiatura mechaniczna");

        Product saved = new Product("Klawiatura", 199.99, "Klawiatura mechaniczna");
        saved.setId(2L);

        when(productRepository.save(any(Product.class))).thenReturn(saved);

        
        ProductResponse response = productService.createProduct(request);

        
        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertEquals("Klawiatura", response.getName());
        assertEquals(199.99, response.getPrice());
        verify(productRepository, times(1)).save(any(Product.class));
        verify(messagePublisher, times(1)).send(eq("CREATED"), eq(2L), eq("Klawiatura"));
    }

    @Test
    void getAllProducts_shouldReturnListOfProducts() {
        
        Product product2 = new Product("Mysz", 89.99, "Mysz bezprzewodowa");
        product2.setId(2L);
        when(productRepository.findAll()).thenReturn(List.of(sampleProduct, product2));

        
        List<ProductResponse> products = productService.getAllProducts();

        
        assertEquals(2, products.size());
        assertEquals("Laptop", products.get(0).getName());
        assertEquals("Mysz", products.get(1).getName());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void deleteProduct_shouldCallRepository_whenProductExists() {

        when(productRepository.findById(1L)).thenReturn(Optional.of(sampleProduct));


        productService.deleteProduct(1L);


        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).deleteById(1L);
        verify(messagePublisher, times(1)).send(eq("DELETED"), eq(1L), eq("Laptop"));
    }


    @Test
    void getProductById_shouldThrowException_whenProductNotFound() {
        
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(999L)
        );
        assertTrue(exception.getMessage().contains("999"));
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    void deleteProduct_shouldThrowException_whenProductNotFound() {

        when(productRepository.findById(999L)).thenReturn(Optional.empty());


        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.deleteProduct(999L)
        );
        verify(productRepository, never()).deleteById(999L);
        verify(messagePublisher, never()).send(any(), any(), any());
    }


    @Test
    void createProduct_shouldThrowException_whenPriceIsNegative() {
        
        ProductRequest request = new ProductRequest();
        request.setName("Monitor");
        request.setPrice(-100.0);
        request.setDescription("Monitor 27 cali");

        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.createProduct(request)
        );
        assertTrue(exception.getMessage().contains("Cena"));
        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_shouldThrowException_whenNameIsBlank() {
        
        ProductRequest request = new ProductRequest();
        request.setName("   ");
        request.setPrice(100.0);
        request.setDescription("Jakiś opis");

        
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.createProduct(request)
        );
        assertTrue(exception.getMessage().contains("Nazwa"));
        verify(productRepository, never()).save(any());
    }

    @Test
    void createProduct_shouldThrowException_whenPriceIsNull() {
        
        ProductRequest request = new ProductRequest();
        request.setName("Monitor");
        request.setPrice(null);
        request.setDescription("Monitor 27 cali");
        
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.createProduct(request)
        );
        verify(productRepository, never()).save(any());
    }
}
