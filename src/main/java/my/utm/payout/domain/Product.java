package my.utm.payout.domain;

import java.math.BigDecimal;

/** M6: a takaful or insurance product customers can reinvest into. status = Active or Retired. */
public record Product(Long id, String code, String name, String category, String description,
                      BigDecimal minAmount, String status) {
}
