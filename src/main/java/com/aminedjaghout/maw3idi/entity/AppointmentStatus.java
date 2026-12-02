package com.aminedjaghout.maw3idi.entity;

/** Lifecycle of an appointment, managed by the business owner. */
public enum AppointmentStatus {
    /** Booked by the client, awaiting the owner's confirmation. */
    PENDING,
    /** Confirmed by the owner — will happen. */
    CONFIRMED,
    /** Cancelled (by owner or client) — frees its slot. */
    CANCELLED
}
