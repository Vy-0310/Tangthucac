package fit.hutech.NguyenHongYenVy.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItem {
    private Long bookId;      // ID của sách
    private String title;     // Tên sách
    private Double price;     // Giá tiền
    private String imageUrl;  // Hình ảnh
    private int quantity;     // Số lượng khách chọn mua
}