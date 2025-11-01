# SPORS: Secure Phone Ownership & Recovery System

### Revolutionizing Mobile Security Infrastructure

---

## Overview

**SPORS** is a next-generation security framework designed to eliminate smartphone theft at a systemic level. Unlike traditional “Find My” or IMEI-blocking systems, SPORS establishes an unbreakable link between devices, verified owners, and a decentralized recovery network — making stolen phones valueless and traceable.

By combining national identity verification, hardware-level binding, offline tracking, and AI-driven prediction, SPORS forms a cohesive infrastructure that transforms phone ownership into a secure, immutable digital identity layer.

---

## Core Architecture

### **1. The Unbreakable Lock (Aadhaar + Hardware ID)**

SPORS permanently binds each device’s **hardware identifiers** (IMEI + Serial Number) to its owner’s **Aadhaar identity** via a centralized national registry.

* Dual-verification ensures cloning or spoofing a single identifier is useless.
* Creates an immutable, cryptographically anchored proof of ownership.
* Enables instant legal and law enforcement verification.

### **2. The People-Powered Network (Offline BLE Tracking)**

SPORS operates a **nationwide, crowd-based recovery network** that functions even when the phone is offline.

* Lost or stolen devices emit secure **Bluetooth Low Energy (BLE)** beacons when disconnected.
* Nearby SPORS-enabled devices automatically detect and relay these beacons with their own GPS data.
* The owner receives continuous, real-time location updates — even if their phone has no internet or SIM.

Every user becomes part of an encrypted, anonymous search grid.

### **3. The Black Market Killer (Secure Resale)**

SPORS dismantles stolen-phone commerce through identity-secured resale validation.

* Buyers scan devices using the SPORS app to verify authenticity:

  * `STATUS: VERIFIED`
  * `STATUS: STOLEN – DO NOT BUY`
* Ownership transfer requires **Aadhaar OTP authorization**, ensuring a verified digital handover.
* Effectively collapses the stolen-device resale market by eliminating unverified activation paths.

### **4. The AI-Powered Shield (Predictive Theft Prevention)**

SPORS includes an **AI microservice** that performs real-time theft risk assessment based on geospatial and behavioral data.

* The app queries the AI engine with live coordinates.
* The model, trained on crime and environmental datasets, returns a **risk score**.
* Users receive proactive alerts when entering statistically high-risk zones.

This converts SPORS from a recovery tool into an **anticipatory defense layer**.

---

## Technology Stack

| Component                  | Technology                 |
| -------------------------- | -------------------------- |
| **Mobile Client**          | Kotlin (Native Android)    |
| **Backend Services**       | Node.js + Express.js       |
| **Database**               | MongoDB                    |
| **AI Microservice**        | Python (FastAPI)           |
| **Communication Protocol** | Bluetooth Low Energy (BLE) |
| **Web Interface**          | Rest.js + Tailwind CSS     |

---

## AI Microservice — Phone-Theft Risk API

**Base URL:** `https://ai-model-ue6w.onrender.com`

### **Endpoints**

#### **1. Health Check**

`GET /health`
Confirms API availability. Returns `"Healthy"` when online.

#### **2. Predict Single Point Risk**

`GET /predict`
Provides risk estimation for a given coordinate.

**Parameters:**

* `lat`: Latitude (required)
* `lon`: Longitude (required)
* `k`: Data points (default 10)
* `model`: Algorithm (default `idw`)
* `Risk Rating`: 0-5

**Example Response:**

```json
{
  "lat": 12.9716,
  "lon": 77.5946,
  "risk": 0.85,
  "model": "idw",
  "k": 10
}
```

#### **3. Predict Batch Risk**

`POST /predict_batch`
Processes multiple coordinates in a single request.

**Example Request:**

```json
{
  "points": [
    { "lat": 12.9716, "lon": 77.5946 },
    { "lat": 19.0760, "lon": 72.8777 }
  ],
  "k": 15,
  "model": "idw"
}
```

**Response:** JSON array of risk predictions for each coordinate.

---

## Strategic Impact

* **Law Enforcement Enablement:** Direct registry queries and recovery workflows.
* **Consumer Trust:** Legally recognized, verified resale pathways.
* **Ecosystem Scale:** Integrates identity, analytics, and public participation into one secure framework.
* **Economic Disruption:** Neutralizes the financial incentive behind phone theft.

---

## Future Scope

1. **Family-Linked Ownership & Recovery Network** — Introduce a hierarchical ownership structure with defined roles (primary owner, family members, trustees). Enables family members to assist with recovery, tracking, or emergency actions using verified consent.
2. **OEM-Level Integration & System Embedding** — SPORS will evolve into a pre-installed service layer integrated directly into Android firmware by OEMs. This ensures system-level enforcement of registry validation and ownership checks.
3. **SPORS-as-a-Service Platform (SaaS for Ecosystem Deployment)** — Offer SPORS as a modular cloud service for governments, carriers, and corporations with APIs for registry, analytics, BLE relaying, and AI scoring.
4. **AI-Driven Predictive Intelligence Layer** — The AI component will evolve into a self-learning system powered by federated and contextual data. It will predict theft not just by location but also by behavioral patterns and real-time variables.
5. **Global Registry & Marketplace Integration** — Expansion into a globally federated ownership verification network and integration with second-hand marketplaces and carriers to ensure device traceability and security worldwide.

---

## References

* PPT Presentation: [Download PPT](https://drive.google.com/file/d/15LEFRlbGmGSTd4i_hTvmL0RDZdtpEJCl/view?usp=sharing)
* Android App Download: [Download APK](https://drive.google.com/file/d/1ekOxrTCPTzatHayMeTP_SwrHF6TO7xUo/view?usp=sharing)

---

## Summary

SPORS is a foundational redefinition of mobile ownership and recovery — a hardware-anchored, identity-verified, AI-enhanced ecosystem designed to render phone theft obsolete.

By scaling through OEM partnerships, national integration, and AI-driven intelligence, SPORS evolves from an app into a core security infrastructure for the Android ecosystem and beyond — intelligent, distributed, and unbreakable.
