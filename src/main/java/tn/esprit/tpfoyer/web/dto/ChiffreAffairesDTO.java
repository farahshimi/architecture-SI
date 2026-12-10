package tn.esprit.tpfoyer.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiffreAffairesDTO {

    private Long idAgence;
    private String nomAgence;
    private BigDecimal chiffreAffaires;
}