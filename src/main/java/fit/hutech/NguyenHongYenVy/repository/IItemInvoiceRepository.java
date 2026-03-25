package fit.hutech.NguyenHongYenVy.repository;

import fit.hutech.NguyenHongYenVy.entities.ItemInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IItemInvoiceRepository extends JpaRepository<ItemInvoice, Long> {
}