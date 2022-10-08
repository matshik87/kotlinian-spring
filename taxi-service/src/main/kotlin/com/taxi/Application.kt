package com.taxi

import com.taxi.dto.request.TaxiBookedEventDto
import com.taxi.enum.TaxiType
import com.taxi.service.TaxiBookingService
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.web.reactive.config.EnableWebFlux
import java.util.*

@EnableWebFlux
@SpringBootApplication
class Application {
    @Bean
    fun applicationRunner(taxiBookingService: TaxiBookingService): ApplicationRunner? {
        return ApplicationRunner { args: ApplicationArguments? ->
            for (i in 0..2) {
                taxiBookingService.book(
                    TaxiBookedEventDto(
                        UUID.randomUUID().toString(),
                        UUID.randomUUID().toString(),
                        LocationGenerator.getLocation(79.865072, 6.927610, 3000),
                        LocationGenerator.getLocation(79.865072, 6.927610, 3000),
                        Date(),
                        1L,
                        TaxiType.MINI
                    )
                )
                    .doOnError { println(it) }
                    .subscribe()
            }
            for (i in 0..2) {
                taxiBookingService.book(
                    TaxiBookedEventDto(
                        UUID.randomUUID().toString(),
                        UUID.randomUUID().toString(),
                        LocationGenerator.getLocation(79.865072, 6.927610, 3000),
                        LocationGenerator.getLocation(79.865072, 6.927610, 3000),
                        Date(),
                        1L,
                        TaxiType.NANO
                    )
                ).subscribe()
            }
            for (i in 0..2) {
                taxiBookingService.book(
                    TaxiBookedEventDto(
                        UUID.randomUUID().toString(),
                        UUID.randomUUID().toString(),
                        LocationGenerator.getLocation(79.865072, 6.927610, 3000),
                        LocationGenerator.getLocation(79.865072, 6.927610, 3000),
                        Date(),
                        1L,
                        TaxiType.VAN
                    )
                ).subscribe()
            }
        }
    }

}

fun main(args: Array<String>): Unit {
    runApplication<Application>(*args)
}