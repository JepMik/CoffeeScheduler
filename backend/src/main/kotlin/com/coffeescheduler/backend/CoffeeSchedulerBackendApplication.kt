package com.coffeescheduler.backend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class CoffeeSchedulerBackendApplication

fun main(args: Array<String>) {
    runApplication<CoffeeSchedulerBackendApplication>(*args)
}
