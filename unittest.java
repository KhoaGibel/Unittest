import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class VShopPaymentServiceTest {

    private VShopPaymentService service;

    @BeforeEach
    void setUp() {
        // Sử dụng Spy để "theo dõi" và có thể can thiệp vào các hàm bên trong class
        service = spy(new VShopPaymentService());
        
        // Ngăn hàm lưu DB chạy thật (vì trong CI không có DB)
        doNothing().when(service).saveTransactionToDB(anyDouble());
    }

    @Test
    @DisplayName("Nên giảm giá 50% khi dùng mã SIEU_SALE_1111")
    void testProcessOrder_SuccessWithVoucher() {
        double inputAmount = 200.0;
        String voucher = "SIEU_SALE_1111";
        
        double result = service.processOrder(inputAmount, voucher);
        
        // 200 - 50% = 100.0
        assertEquals(100.0, result, "Giá trị sau giảm giá phải là 100.0");
        
        // Kiểm tra xem hàm saveTransactionToDB có được gọi đúng giá trị 100.0 không
        verify(service, times(1)).saveTransactionToDB(100.0);
    }

    @Test
    @DisplayName("Không giảm giá khi dùng mã sai")
    void testProcessOrder_NoDiscountWithWrongVoucher() {
        double inputAmount = 200.0;
        String voucher = "SAI_MA_ROI";
        
        double result = service.processOrder(inputAmount, voucher);
        
        assertEquals(200.0, result, "Không được giảm giá khi mã sai");
    }
}