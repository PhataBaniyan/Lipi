package com.allient.lipi

/** Stamps for work fields: flowcharts, software, interface design, architecture and circuits. */
internal object WorkStamps {
    val all: List<Stamps.Stamp> by lazy {
        WorkStampsFlow.flowchart + WorkStampsFlow.software + WorkStampsInterface.all + WorkStampsArchitecture.all + WorkStampsCircuits.all
    }
}
