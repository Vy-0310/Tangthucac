package fit.hutech.NguyenHongYenVy.services;

import fit.hutech.NguyenHongYenVy.entities.Invoice;
import fit.hutech.NguyenHongYenVy.repository.IInvoiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderScheduler {

    private final IInvoiceRepository invoiceRepository;

    // Hệ thống cứ mỗi 10 giây sẽ âm thầm quét qua toàn bộ đơn hàng 1 lần
    @Scheduled(fixedRate = 10000)
    public void autoUpdateOrderStatus() {
        List<Invoice> invoices = invoiceRepository.findAll();
        long now = System.currentTimeMillis();

        for (Invoice invoice : invoices) {
            // Bỏ qua nếu đơn hàng đã giao xong (status >= 2 là đang giao)
            if (invoice.getStatus() != null && invoice.getStatus() < 2) {
                long orderTime = invoice.getInvoiceDate().getTime();
                long timePassed = now - orderTime; // Tính thời gian trôi qua (bằng mili-giây)

                if (invoice.getStatus() == 0 && timePassed >= 30000) {
                    // Trôi qua 30 giây -> Đổi sang Đóng gói (1)
                    invoice.setStatus(1);
                    invoiceRepository.save(invoice);
                    System.out.println("🔄 Đơn #" + invoice.getId() + " đã tự chuyển sang NIÊM PHONG");
                }
                else if (invoice.getStatus() == 1 && timePassed >= 60000) {
                    // Trôi qua 60 giây (từ lúc đặt) -> Đổi sang Đang giao (2)
                    invoice.setStatus(2);
                    invoiceRepository.save(invoice);
                    System.out.println("🚀 Đơn #" + invoice.getId() + " đã tự chuyển sang GIAO HỎA TỐC");
                }
            }
        }
    }
}