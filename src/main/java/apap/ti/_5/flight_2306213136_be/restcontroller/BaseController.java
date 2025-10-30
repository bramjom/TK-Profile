package apap.ti._5.flight_2306213136_be.restcontroller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import apap.ti._5.flight_2306213136_be.dto.BaseResponseDTO;
import apap.ti._5.flight_2306213136_be.dto.ReadDashboardDTO;
import apap.ti._5.flight_2306213136_be.restservice.DashboardService;

import java.util.Date;
import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api")
public class BaseController {

    @Autowired
    DashboardService dashboardService;

    public static final String BASE_URL = "";


    @GetMapping(BASE_URL)
    public ResponseEntity<BaseResponseDTO<ReadDashboardDTO>> getSummary(
            ) {
        var baseResponseDTO = new BaseResponseDTO<ReadDashboardDTO>();
        
        ReadDashboardDTO summaryData = dashboardService.getSummary();
        baseResponseDTO.setStatus(HttpStatus.OK.value());
        baseResponseDTO.setData(summaryData);
        baseResponseDTO.setMessage("Dashboard summary data retrieved successfully");
        baseResponseDTO.setTimestamp(new Date());

        return new ResponseEntity<>(baseResponseDTO, HttpStatus.OK);
    }
}
