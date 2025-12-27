package com.vm.ersiandroid

import com.arcgismaps.httpcore.Response
import java.io.BufferedReader

class ResLog(res: Response) {

    init {
//        val jsonString1: String = res.body.toString()
//        println("rr1:$jsonString1")
//
//        val jsonString2: String =
//            res.body!!.byteStream().bufferedReader().use(BufferedReader::readText)
//        println("rr2:$jsonString2")

//        val jsonString3: String = res.body?.bytes()?.decodeToString().toString()
//        println("rr3:$jsonString3")

//        val jsonString4: String = res.body?.bytes()?.contentToString().toString()
//        println("rr4:$jsonString4")



        println("rr5:${res.body.toString()}")

    }
}