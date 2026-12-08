package br.com.odontolivreval.core.demo

import java.io.IOException
import java.math.BigDecimal
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

internal data class AppointmentRecord(
    val id: Long,
    val patientId: Long,
    val day: Long,
    val minute: Int,
    val cancelled: Boolean,
    val durationMinutes: Int = minOf(defaultAppointmentMinutes, 1440 - minute),
    val returnOfId: Long? = null,
) {
    val endMinute: Int get() = minute + durationMinutes

    fun overlaps(start: Int, end: Int): Boolean = minute < end && start < endMinute
}

data class PatientRecord(
    val id: Long,
    val patientId: Long,
    val birthDate: String = "",
    val phone: String = "",
    val complaint: String = "",
    val history: String = "",
    val observations: String = "",
)

data class VisitRecord(
    val id: Long,
    val patientId: Long,
    val visitDay: Long,
    val visitMinute: Int,
    val complaint: String = "",
    val anamnesis: String = "",
    val diagnosis: String = "",
    val conduct: String = "",
    val observations: String = "",
    val odontogram: Map<String, String> = emptyMap(),
    val professionalName: String = "",
    val professionalCro: String = "",
    val professionalCroUf: String = "",
    val recordedAtMillis: Long? = null,
    val previousVisitId: Long? = null,
)

data class PatientRecordDraft(
    val patientId: Long,
    val record: PatientRecord,
    val visit: VisitRecord,
)

internal data class ClinicSnapshot(
    val patients: List<DemoPatient> = emptyList(),
    val appointments: List<AppointmentRecord> = emptyList(),
    val patientRecords: List<PatientRecord> = emptyList(),
    val visits: List<VisitRecord> = emptyList(),
    val radiographs: List<StoredRadiograph> = emptyList(),
    val prescriptions: List<StoredPrescription> = emptyList(),
    val documentPhotos: List<StoredDocumentPhoto> = emptyList(),
    val digitalSignatures: List<StoredDigitalSignature> = emptyList(),
    val medicalCertificates: List<StoredMedicalCertificate> = emptyList(),
    val treatmentPlans: List<StoredTreatmentPlan> = emptyList(),
    val treatmentProcedures: List<StoredTreatmentProcedure> = emptyList(),
    val treatmentBudgets: List<StoredTreatmentBudget> = emptyList(),
    val informedConsents: List<StoredInformedConsent> = emptyList(),
    val documentSignatures: List<StoredDocumentSignature> = emptyList(),
    val documentHashes: List<StoredDocumentHash> = emptyList(),
    val reminders: List<StoredReminder> = emptyList(),
    val reminderSettings: List<StoredReminderSettings> = emptyList(),
    val professional: ProfessionalProfile = ProfessionalProfile(),
    val patientRecordDrafts: List<PatientRecordDraft> = emptyList(),
) {
    fun hasPatientHistory(patientId: Long): Boolean =
        appointments.any { it.patientId == patientId } ||
            patientRecords.any { it.patientId == patientId } ||
            visits.any { it.patientId == patientId } ||
            patientRecordDrafts.any { it.patientId == patientId } ||
            radiographs.any { it.file.patientId == patientId } ||
            prescriptions.any { it.file.patientId == patientId } ||
            documentPhotos.any { it.file.patientId == patientId } ||
            digitalSignatures.any { it.file.patientId == patientId } ||
            medicalCertificates.any { it.file.patientId == patientId } ||
            treatmentPlans.any { it.file.patientId == patientId } ||
            treatmentBudgets.any { it.file.patientId == patientId } ||
            informedConsents.any { it.file.patientId == patientId } ||
            documentSignatures.any { it.file.patientId == patientId } ||
            documentHashes.any { it.file.patientId == patientId } ||
            reminders.any { it.file.patientId == patientId } ||
            reminderSettings.any { it.file.patientId == patientId }

    fun encode(): ByteArray = JSONObject()
        .put("version", currentVersion)
        .put("professional", JSONObject()
            .put("name", professional.name)
            .put("cro", professional.cro)
            .put("croUF", professional.croUF)
            .put("cpf", professional.cpf ?: JSONObject.NULL)
            .put("specialty", professional.specialty)
            .put("clinicName", professional.clinicName)
            .put("address", professional.address)
            .put("phone", professional.phone)
            .put("email", professional.email ?: JSONObject.NULL)
            .put("logoFileId", professional.logoFileId ?: JSONObject.NULL))
        .put("patients", JSONArray().apply {
            patients.forEach { put(JSONArray().put(it.id).put(it.name)) }
        })
        .put("appointments", JSONArray().apply {
            appointments.forEach {
                put(JSONArray().put(it.id).put(it.patientId).put(it.day).put(it.minute)
                    .put(it.cancelled).put(it.durationMinutes).put(it.returnOfId ?: JSONObject.NULL))
            }
        })
        .put("patientRecords", JSONArray().apply {
            patientRecords.forEach {
                put(JSONArray().put(it.id).put(it.patientId).put(it.birthDate).put(it.phone)
                    .put(it.complaint).put(it.history).put(it.observations))
            }
        })
        .put("visits", JSONArray().apply {
            visits.forEach {
                put(JSONArray().put(it.id).put(it.patientId).put(it.visitDay).put(it.visitMinute)
                    .put(it.complaint).put(it.anamnesis).put(it.diagnosis).put(it.conduct).put(it.observations)
                    .put(JSONArray(it.odontogram.entries.toList().sortedBy { it.key }.map { pair -> JSONArray().put(pair.key).put(pair.value) }))
                    .put(it.professionalName).put(it.professionalCro).put(it.professionalCroUf)
                    .put(it.recordedAtMillis ?: JSONObject.NULL).put(it.previousVisitId ?: JSONObject.NULL))
            }
        })
        .put("patientRecordDrafts", JSONArray().apply {
            patientRecordDrafts.forEach { draft ->
                put(JSONArray()
                    .put(draft.patientId)
                    .put(draft.record.id).put(draft.record.patientId)
                    .put(draft.record.birthDate).put(draft.record.phone)
                    .put(draft.record.complaint).put(draft.record.history).put(draft.record.observations)
                    .put(draft.visit.id).put(draft.visit.patientId)
                    .put(draft.visit.visitDay).put(draft.visit.visitMinute)
                    .put(draft.visit.complaint).put(draft.visit.anamnesis)
                    .put(draft.visit.diagnosis).put(draft.visit.conduct).put(draft.visit.observations)
                    .put(JSONArray(draft.visit.odontogram.entries.toList().sortedBy { it.key }
                        .map { pair -> JSONArray().put(pair.key).put(pair.value) })))
            }
        })
        .put("radiographs", JSONArray().apply {
            radiographs.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId).putReference(it.content))
            }
        })
        .put("prescriptions", JSONArray().apply {
            prescriptions.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId).put(it.file.name)
                    .put(it.file.format.name).putReference(it.content).put(it.file.archivedDocument)
                    .put(it.file.evolutionId ?: JSONObject.NULL))
            }
        })
        .put("documentPhotos", JSONArray().apply {
            documentPhotos.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId).putReference(it.content))
            }
        })
        .put("digitalSignatures", JSONArray().apply {
            digitalSignatures.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId ?: JSONObject.NULL)
                    .put(it.file.documentType ?: JSONObject.NULL)
                    .put(it.file.createdAt)
                    .putReference(it.content))
            }
        })
        .put("medicalCertificates", JSONArray().apply {
            medicalCertificates.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId)
                    .put(it.file.type.name).put(it.file.status.name)
                    .put(it.file.title).put(it.file.serviceDate.toEpochDay())
                    .put(it.file.leaveDays).put(it.file.version)
                    .put(it.file.originalId ?: JSONObject.NULL)
                    .put(it.file.createdAt)
                    .put(it.file.cancelledReason ?: JSONObject.NULL)
                    .put(it.file.cancelledAt ?: JSONObject.NULL)
                    .putReference(it.content))
            }
        })
        .put("treatmentPlans", JSONArray().apply {
            treatmentPlans.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId)
                    .put(it.file.title).put(it.file.description)
                    .put(it.file.estimatedSessions).put(it.file.status)
                    .put(it.file.createdAt).put(it.file.updatedAt)
                    .putReference(it.content))
            }
        })
        .put("treatmentProcedures", JSONArray().apply {
            treatmentProcedures.forEach {
                put(JSONArray().put(it.file.id).put(it.file.planId)
                    .put(it.file.description).put(it.file.tooth ?: JSONObject.NULL)
                    .put(it.file.surface ?: JSONObject.NULL)
                    .put(it.file.quantity).put(it.file.unitValue.toPlainString())
                    .put(it.file.totalValue.toPlainString())
                    .put(it.file.treatmentStage).put(it.file.status.name)
                    .putReference(it.content))
            }
        })
        .put("treatmentBudgets", JSONArray().apply {
            treatmentBudgets.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId).put(it.file.planId)
                    .put(it.file.budgetNumber).put(it.file.status.name)
                    .put(it.file.revision).put(it.file.originalId ?: JSONObject.NULL)
                    .put(it.file.issueDate.toEpochDay()).put(it.file.validityDays)
                    .put(it.file.createdAt).put(it.file.updatedAt)
                    .putReference(it.content))
            }
        })
        .put("informedConsents", JSONArray().apply {
            informedConsents.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId)
                    .put(it.file.type.name).put(it.file.status.name)
                    .put(it.file.title).put(it.file.procedure)
                    .put(it.file.version).put(it.file.originalId ?: JSONObject.NULL)
                    .put(it.file.planId ?: JSONObject.NULL)
                    .put(it.file.procedureId ?: JSONObject.NULL)
                    .put(it.file.createdAt)
                    .put(it.file.revokedReason ?: JSONObject.NULL)
                    .put(it.file.revokedAt ?: JSONObject.NULL)
                    .putReference(it.content))
            }
        })
        .put("documentSignatures", JSONArray().apply {
            documentSignatures.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId)
                    .put(it.file.documentType).put(it.file.documentId)
                    .put(it.file.documentVersion).put(it.file.modality.name)
                    .put(it.file.status.name).put(it.file.signedAt)
                    .put(it.file.identificationRole ?: JSONObject.NULL)
                    .put(it.file.identificationName ?: JSONObject.NULL)
                    .put(it.file.identificationDocument ?: JSONObject.NULL)
                    .put(it.file.identificationRegistrationNumber ?: JSONObject.NULL)
                    .putReference(it.content))
            }
        })
        .put("documentHashes", JSONArray().apply {
            documentHashes.forEach {
                put(JSONArray().put(it.file.id).put(it.file.patientId)
                    .put(it.file.documentType).put(it.file.documentId)
                    .put(it.file.documentVersion).put(it.file.hashAlgorithm)
                    .put(it.file.hashValue).put(it.file.calculatedAt)
                    .put(it.file.integrityState)
                    .putReference(it.content))
            }
        })
        .put("reminders", JSONArray().apply {
            reminders.forEach {
                put(JSONArray().put(it.file.id).put(it.file.appointmentId)
                    .put(it.file.type.name).put(it.file.enabled)
                    .put(it.file.customMinutes ?: JSONObject.NULL)
                    .put(it.file.sent).put(it.file.sentAt ?: JSONObject.NULL)
                    .putReference(it.content))
            }
        })
        .put("reminderSettings", JSONArray().apply {
            reminderSettings.forEach {
                put(JSONArray().put(it.file.patientId)
                    .put(it.file.reminders24h).put(it.file.reminders2h).put(it.file.reminders30m)
                    .put(it.file.customMinutes ?: JSONObject.NULL)
                    .put(it.file.customEnabled)
                    .putReference(it.content))
            }
        })
        .toString()
        .toByteArray(Charsets.UTF_8)

    fun attachments(): List<AttachmentContent> =
        radiographs.map { it.content } + prescriptions.map { it.content } +
            documentPhotos.map { it.content } + digitalSignatures.map { it.content } +
            medicalCertificates.map { it.content } +
            treatmentPlans.map { it.content } +
            treatmentProcedures.map { it.content } +
            treatmentBudgets.map { it.content } +
            informedConsents.map { it.content } +
            documentSignatures.map { it.content } +
            documentHashes.map { it.content } +
            reminders.map { it.content } +
            reminderSettings.map { it.content }

    fun mapAttachments(transform: (AttachmentContent) -> AttachmentContent): ClinicSnapshot = copy(
        radiographs = radiographs.map { it.copy(content = transform(it.content)) },
        prescriptions = prescriptions.map { it.copy(content = transform(it.content)) },
        documentPhotos = documentPhotos.map { it.copy(content = transform(it.content)) },
        digitalSignatures = digitalSignatures.map { it.copy(content = transform(it.content)) },
        medicalCertificates = medicalCertificates.map { it.copy(content = transform(it.content)) },
        treatmentPlans = treatmentPlans.map { it.copy(content = transform(it.content)) },
        treatmentProcedures = treatmentProcedures.map { it.copy(content = transform(it.content)) },
        treatmentBudgets = treatmentBudgets.map { it.copy(content = transform(it.content)) },
        informedConsents = informedConsents.map { it.copy(content = transform(it.content)) },
        documentSignatures = documentSignatures.map { it.copy(content = transform(it.content)) },
        documentHashes = documentHashes.map { it.copy(content = transform(it.content)) },
        reminders = reminders.map { it.copy(content = transform(it.content)) },
        reminderSettings = reminderSettings.map { it.copy(content = transform(it.content)) },
    )

    private fun JSONArray.putReference(content: AttachmentContent): JSONArray {
        val reference = content as? AttachmentRef ?: throw IOException("Embedded attachment must be migrated")
        return put(reference.token).put(reference.size)
    }

    fun validate() {
        val patientIds = patients.map { it.id }.toSet()
        val appointmentOwners = appointments.associate { it.id to it.patientId }
        val contents = attachments()
        val references = contents.filterIsInstance<AttachmentRef>()
        if (patientIds.size != patients.size ||
            patients.any { it.id <= 0 || it.name.isBlank() || it.name.length > 100 } ||
            appointments.map { it.id }.toSet().size != appointments.size ||
            appointments.any {
                it.id <= 0 || it.patientId !in patientIds || it.day !in minDay..maxDay ||
                    it.minute !in 0..1439 || it.durationMinutes !in 1..maxAppointmentMinutes ||
                    it.endMinute > 1440 || it.returnOfId?.let { parent ->
                        parent >= it.id || appointmentOwners[parent] != it.patientId
                    } == true
            } ||
            appointments.filterNot { it.cancelled }.distinctBy { it.day to it.minute }.size !=
            appointments.count { !it.cancelled } ||
            patientRecords.map { it.id }.toSet().size != patientRecords.size ||
            patientRecords.any {
                it.id <= 0 || it.patientId !in patientIds
            } ||
            patientRecords.map { it.patientId }.toSet().size != patientRecords.size ||
            visits.map { it.id }.toSet().size != visits.size ||
            visits.any {
                it.id <= 0 || it.patientId !in patientIds || it.visitDay !in minDay..maxDay ||
                    it.visitMinute !in 0..1439
            }
            || patientRecordDrafts.map { it.patientId }.toSet().size != patientRecordDrafts.size
            || patientRecordDrafts.any { draft ->
                draft.patientId <= 0 || draft.patientId !in patientIds ||
                    draft.record.patientId != draft.patientId || draft.record.id < 0 ||
                    draft.visit.patientId != draft.patientId || draft.visit.id < 0 ||
                    draft.visit.visitDay !in minDay..maxDay || draft.visit.visitMinute !in 0..1439
            }
            || radiographs.map { it.file.id }.toSet().size != radiographs.size
            || radiographs.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || prescriptions.map { it.file.id }.toSet().size != prescriptions.size
            || prescriptions.any {
                it.file.id <= 0 || it.file.patientId !in patientIds ||
                    it.file.name.length !in 1..120 || (it.file.archivedDocument && it.file.format != PrescriptionFormat.PDF) ||
                    (it.file.evolutionId != null && (!it.file.archivedDocument ||
                        visits.none { visit -> visit.id == it.file.evolutionId && visit.patientId == it.file.patientId }))
            }
            || documentPhotos.map { it.file.id }.toSet().size != documentPhotos.size
            || documentPhotos.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || digitalSignatures.map { it.file.id }.toSet().size != digitalSignatures.size
            || digitalSignatures.any {
                it.file.id <= 0 ||
                    (it.file.patientId != null && it.file.patientId !in patientIds)
            }
            || medicalCertificates.map { it.file.id }.toSet().size != medicalCertificates.size
            || medicalCertificates.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || medicalCertificates.any { it.file.title.length !in 1..120 }
            || medicalCertificates.any { !it.content.valid }
            || treatmentPlans.map { it.file.id }.toSet().size != treatmentPlans.size
            || treatmentPlans.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || treatmentPlans.any { it.file.title.length !in 1..120 }
            || treatmentPlans.any { !it.content.valid }
            || treatmentProcedures.map { it.file.id }.toSet().size != treatmentProcedures.size
            || treatmentProcedures.any { it.file.id <= 0 || it.file.planId <= 0 }
            || treatmentProcedures.any { it.file.description.isBlank() }
            || treatmentProcedures.any { it.file.quantity < 1 }
            || treatmentProcedures.any { !it.content.valid }
            || treatmentBudgets.map { it.file.id }.toSet().size != treatmentBudgets.size
            || treatmentBudgets.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || treatmentBudgets.any { !it.content.valid }
            || informedConsents.map { it.file.id }.toSet().size != informedConsents.size
            || informedConsents.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || informedConsents.any { it.file.title.length !in 1..120 }
            || informedConsents.any { !it.content.valid }
            || documentSignatures.map { it.file.id }.toSet().size != documentSignatures.size
            || documentSignatures.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || documentHashes.map { it.file.id }.toSet().size != documentHashes.size
            || documentHashes.any { it.file.id <= 0 || it.file.patientId !in patientIds }
            || reminders.map { it.file.id }.toSet().size != reminders.size
            || reminders.any { it.file.id <= 0 || it.file.appointmentId <= 0 }
            || reminders.any { !it.content.valid }
            || reminderSettings.map { it.file.patientId }.toSet().size != reminderSettings.size
            || reminderSettings.any { it.file.patientId <= 0 }
            || reminderSettings.any { !it.content.valid }
            || contents.any { !it.valid }
            || references.map { it.token }.toSet().size != references.size
            || references.sumOf { it.size.toLong() } > maxAttachmentTotal
            || professional.name.length > ProfessionalProfile.MAX_NAME
            || professional.cro.length > ProfessionalProfile.MAX_CRO
            || professional.croUF.length > ProfessionalProfile.MAX_CRO_UF
            || professional.cpf.length > ProfessionalProfile.MAX_CPF
            || professional.specialty.length > ProfessionalProfile.MAX_SPECIALTY
            || professional.clinicName.length > ProfessionalProfile.MAX_CLINIC
            || professional.address.length > ProfessionalProfile.MAX_ADDRESS
            || professional.phone.length > ProfessionalProfile.MAX_PHONE
            || professional.email.length > ProfessionalProfile.MAX_EMAIL
        ) throw IOException("Invalid clinic data")
    }

    companion object {
        fun decode(bytes: ByteArray): ClinicSnapshot {
            val root = JSONObject(bytes.toString(Charsets.UTF_8))
            val version = root.optInt("version", 1)
            if (version !in 1..currentVersion) throw IOException("Unsupported clinic data version")

            val patients = root.getJSONArray("patients").rows {
                DemoPatient(it.integer(0), it.get(1) as? String ?: throw IOException("Invalid patient name"))
            }

            val appointments = if (version >= 2 || root.has("appointments")) {
                root.getJSONArray("appointments").rows {
                    val minute = it.integer(3)
                    if (minute !in 0L..1439L) throw IOException("Invalid appointment time")
                    val cancelled = it.get(4) as? Boolean ?: throw IOException("Invalid appointment status")
                    val base = AppointmentRecord(it.integer(0), it.integer(1), it.integer(2), minute.toInt(), cancelled)
                    if (version < 6) base else {
                        val duration = it.integer(5)
                        if (duration !in 1L..maxAppointmentMinutes.toLong()) throw IOException("Invalid appointment duration")
                        base.copy(
                            durationMinutes = duration.toInt(),
                            returnOfId = if (it.isNull(6)) null else it.integer(6),
                        )
                    }
                }
            } else {
                emptyList()
            }

            val patientRecords = if (version >= 2 && root.has("patientRecords")) {
                root.getJSONArray("patientRecords").rows {
                    PatientRecord(
                        it.integer(0), it.integer(1),
                        it.get(2) as? String ?: "",
                        it.get(3) as? String ?: "",
                        it.get(4) as? String ?: "",
                        it.get(5) as? String ?: "",
                        it.get(6) as? String ?: "",
                    )
                }
            } else {
                emptyList()
            }

            val visits = if (version >= 2 && root.has("visits")) {
                root.getJSONArray("visits").rows {
                    val odontogram = if (version >= 2 && it.length() > 9 && it.get(9) is JSONArray) {
                        val arr = it.getJSONArray(9)
                        val map = mutableMapOf<String, String>()
                        for (i in 0 until arr.length()) {
                            val pair = arr.getJSONArray(i)
                            val key = if (version >= 4) pair.getString(0) else pair.getInt(0).toString()
                            map[key] = pair.getString(1)
                        }
                        map.toMap()
                    } else {
                        emptyMap()
                    }
                    VisitRecord(
                        it.integer(0), it.integer(1), it.integer(2), it.integer(3).toInt(),
                        it.get(4) as? String ?: "",
                        it.get(5) as? String ?: "",
                        it.get(6) as? String ?: "",
                        it.get(7) as? String ?: "",
                        it.get(8) as? String ?: "",
                        odontogram,
                        professionalName = it.optString(10, ""),
                        professionalCro = it.optString(11, ""),
                        professionalCroUf = it.optString(12, ""),
                        recordedAtMillis = if (it.isNull(13)) null else it.integer(13),
                        previousVisitId = if (it.isNull(14)) null else it.integer(14),
                    )
                }
            } else {
                emptyList()
            }

            val patientRecordDrafts = if (version >= 17 && root.has("patientRecordDrafts")) {
                root.getJSONArray("patientRecordDrafts").rows {
                    val odontogramArray = it.getJSONArray(17)
                    val odontogram = buildMap {
                        for (index in 0 until odontogramArray.length()) {
                            val pair = odontogramArray.getJSONArray(index)
                            put(pair.getString(0), pair.getString(1))
                        }
                    }
                    val patientId = it.integer(0)
                    PatientRecordDraft(
                        patientId = patientId,
                        record = PatientRecord(
                            id = it.integer(1), patientId = it.integer(2),
                            birthDate = it.getString(3), phone = it.getString(4),
                            complaint = it.getString(5), history = it.getString(6),
                            observations = it.getString(7),
                        ),
                        visit = VisitRecord(
                            id = it.integer(8), patientId = it.integer(9),
                            visitDay = it.integer(10), visitMinute = it.integer(11).toInt(),
                            complaint = it.getString(12), anamnesis = it.getString(13),
                            diagnosis = it.getString(14), conduct = it.getString(15),
                            observations = it.getString(16), odontogram = odontogram,
                        ),
                    )
                }
            } else emptyList()

            val radiographs = if (version >= 3) {
                root.getJSONArray("radiographs").rows {
                    StoredRadiograph(Radiograph(it.integer(0), it.integer(1)), it.attachment(version, 2))
                }
            } else emptyList()

            val prescriptions = if (version >= 3 && root.has("prescriptions")) {
                root.getJSONArray("prescriptions").rows {
                    val format = PrescriptionFormat.entries.firstOrNull { format -> format.name == it.getString(3) }
                        ?: throw IOException("Invalid prescription format")
                    val archived = version >= 10 && it.getBoolean(6)
                    val evolutionId = if (version >= 19 && !it.isNull(7)) it.integer(7) else null
                    StoredPrescription(
                        PrescriptionFile(it.integer(0), it.integer(1), it.getString(2), format, archived, evolutionId),
                        it.attachment(version, 4),
                    )
                }
            } else emptyList()

            val documentPhotos = if (version >= 8 && root.has("documentPhotos")) {
                root.getJSONArray("documentPhotos").rows {
                    StoredDocumentPhoto(DocumentPhoto(it.integer(0), it.integer(1)), it.attachment(version, 2))
                }
            } else emptyList()

            val digitalSignatures = if (version >= 9 && root.has("digitalSignatures")) {
                root.getJSONArray("digitalSignatures").rows {
                    val patientId = if (it.isNull(2)) null else it.integer(2)
                    val documentType = if (it.isNull(3)) null else it.getString(3)
                    val createdAt = it.optLong(4, System.currentTimeMillis())
                    StoredDigitalSignature(
                        DigitalSignature(it.integer(0), patientId, documentType, createdAt),
                        it.attachment(version, 5),
                    )
                }
            } else emptyList()

            val medicalCertificates = if (version >= 12 && root.has("medicalCertificates")) {
                root.getJSONArray("medicalCertificates").rows {
                    val type = CertificateType.valueOf(it.getString(2))
                    val status = CertificateStatus.valueOf(it.getString(3))
                    val serviceDate = LocalDate.ofEpochDay(it.integer(4))
                    val cancelledReason = if (it.isNull(10)) null else it.getString(10)
                    val cancelledAt = if (it.isNull(11)) null else LocalDate.ofEpochDay(it.integer(11))
                    StoredMedicalCertificate(
                        MedicalCertificateFile(
                            id = it.integer(0),
                            patientId = it.integer(1),
                            type = type,
                            status = status,
                            title = it.getString(4),
                            serviceDate = serviceDate,
                            leaveDays = it.integer(5).toInt(),
                            version = it.integer(6).toInt(),
                            originalId = if (it.isNull(7)) null else it.integer(7),
                            createdAt = it.optLong(8, System.currentTimeMillis()),
                            cancelledReason = cancelledReason,
                            cancelledAt = cancelledAt,
                        ),
                        it.attachment(version, 9),
                    )
                }
            } else emptyList()

            val treatmentPlans = if (version >= 13 && root.has("treatmentPlans")) {
                root.getJSONArray("treatmentPlans").rows {
                    StoredTreatmentPlan(
                        TreatmentPlanFile(
                            id = it.integer(0),
                            patientId = it.integer(1),
                            title = it.getString(2),
                            description = it.getString(3),
                            estimatedSessions = it.integer(4).toInt(),
                            status = it.getString(5),
                            createdAt = it.optLong(6, System.currentTimeMillis()),
                            updatedAt = it.optLong(7, System.currentTimeMillis()),
                        ),
                        it.attachment(version, 8),
                    )
                }
            } else emptyList()

            val treatmentProcedures = if (version >= 13 && root.has("treatmentProcedures")) {
                root.getJSONArray("treatmentProcedures").rows {
                    StoredTreatmentProcedure(
                        TreatmentProcedureFile(
                            id = it.integer(0),
                            planId = it.integer(1),
                            description = it.getString(2),
                            tooth = if (it.isNull(3)) null else it.getString(3),
                            surface = if (it.isNull(4)) null else it.getString(4),
                            quantity = it.integer(5).toInt(),
                            unitValue = BigDecimal(it.getString(6)),
                            totalValue = BigDecimal(it.getString(7)),
                            treatmentStage = it.integer(8).toInt(),
                            status = ProcedureStatus.valueOf(it.getString(9)),
                        ),
                        it.attachment(version, 10),
                    )
                }
            } else emptyList()

            val treatmentBudgets = if (version >= 13 && root.has("treatmentBudgets")) {
                root.getJSONArray("treatmentBudgets").rows {
                    StoredTreatmentBudget(
                        TreatmentBudgetFile(
                            id = it.integer(0),
                            patientId = it.integer(1),
                            planId = it.integer(2),
                            budgetNumber = it.getString(3),
                            status = BudgetStatus.valueOf(it.getString(4)),
                            revision = it.integer(5).toInt(),
                            originalId = if (it.isNull(6)) null else it.integer(6),
                            issueDate = LocalDate.ofEpochDay(it.integer(7)),
                            validityDays = it.integer(8).toInt(),
                            createdAt = it.optLong(9, System.currentTimeMillis()),
                            updatedAt = it.optLong(10, System.currentTimeMillis()),
                        ),
                        it.attachment(version, 11),
                    )
                }
            } else emptyList()

            val informedConsents = if (version >= 14 && root.has("informedConsents")) {
                root.getJSONArray("informedConsents").rows {
                    StoredInformedConsent(
                        InformedConsentFile(
                            id = it.integer(0),
                            patientId = it.integer(1),
                            type = ConsentType.valueOf(it.getString(2)),
                            status = ConsentStatus.valueOf(it.getString(3)),
                            title = it.getString(4),
                            procedure = it.getString(5),
                            version = it.integer(6).toInt(),
                            originalId = if (it.isNull(7)) null else it.integer(7),
                            planId = if (it.isNull(8)) null else it.integer(8),
                            procedureId = if (it.isNull(9)) null else it.integer(9),
                            issueDate = if (it.isNull(10)) LocalDate.now() else LocalDate.ofEpochDay(it.integer(10)),
                            createdAt = it.optLong(11, System.currentTimeMillis()),
                            revokedReason = if (it.isNull(12)) null else it.getString(12),
                            revokedAt = if (it.isNull(13)) null else LocalDate.ofEpochDay(it.integer(13)),
                        ),
                        it.attachment(version, 14),
                    )
                }
            } else emptyList()

            val documentSignatures = if (version >= 15 && root.has("documentSignatures")) {
                root.getJSONArray("documentSignatures").rows {
                    StoredDocumentSignature(
                        DocumentSignatureFile(
                            id = it.integer(0),
                            patientId = it.integer(1),
                            documentType = it.getString(2),
                            documentId = it.integer(3),
                            documentVersion = it.integer(4).toInt(),
                            modality = SignatureModality.valueOf(it.getString(5)),
                            status = SignatureStatus.valueOf(it.getString(6)),
                            signedAt = it.optLong(7, System.currentTimeMillis()),
                            identificationRole = if (it.isNull(8)) null else it.getString(8),
                            identificationName = if (it.isNull(9)) null else it.getString(9),
                            identificationDocument = if (version >= 16 && !it.isNull(10)) it.getString(10) else null,
                            identificationRegistrationNumber = if (version >= 16 && !it.isNull(11)) it.getString(11) else null,
                        ),
                        it.attachment(version, if (version >= 16) 12 else 10),
                    )
                }
            } else emptyList()

            val documentHashes = if (version >= 15 && root.has("documentHashes")) {
                root.getJSONArray("documentHashes").rows {
                    StoredDocumentHash(
                        DocumentHashFile(
                            id = it.integer(0),
                            patientId = it.integer(1),
                            documentType = it.getString(2),
                            documentId = it.integer(3),
                            documentVersion = it.integer(4).toInt(),
                            hashAlgorithm = it.getString(5),
                            hashValue = it.getString(6),
                            calculatedAt = it.optLong(7, System.currentTimeMillis()),
                            integrityState = it.getString(8),
                        ),
                        it.attachment(version, 9),
                    )
                }
            } else emptyList()

            val reminders = if (version >= 16 && root.has("reminders")) {
                root.getJSONArray("reminders").rows {
                    StoredReminder(
                        ReminderFile(
                            id = it.integer(0),
                            patientId = it.integer(1),
                            appointmentId = it.integer(2),
                            type = ReminderType.valueOf(it.getString(3)),
                            enabled = it.getBoolean(4),
                            customMinutes = if (it.isNull(5)) null else it.integer(5).toInt(),
                            sent = it.getBoolean(6),
                            sentAt = if (it.isNull(7)) null else it.optLong(7),
                        ),
                        it.attachment(version, 8),
                    )
                }
            } else emptyList()

            val reminderSettings = if (version >= 16 && root.has("reminderSettings")) {
                root.getJSONArray("reminderSettings").rows {
                    StoredReminderSettings(
                        ReminderSettingsFile(
                            patientId = it.integer(0),
                            reminders24h = it.getBoolean(1),
                            reminders2h = it.getBoolean(2),
                            reminders30m = it.getBoolean(3),
                            customMinutes = if (it.isNull(4)) null else it.integer(4).toInt(),
                            customEnabled = it.getBoolean(5),
                        ),
                        it.attachment(version, 6),
                    )
                }
            } else emptyList()

            val professional = if (version >= 7 && root.has("professional")) {
                val json = root.getJSONObject("professional")
                ProfessionalProfile(
                    name = json.optString("name", ""),
                    cro = json.optString("cro", ""),
                    croUF = json.optString("croUF", ""),
                    cpf = json.optString("cpf")?.takeIf { it.isNotBlank() } ?: "",
                    specialty = json.optString("specialty", ""),
                    clinicName = json.optString("clinicName", ""),
                    address = json.optString("address", ""),
                    phone = json.optString("phone", ""),
                    email = json.optString("email")?.takeIf { it.isNotBlank() } ?: "",
                    logoFileId = if (json.isNull("logoFileId")) null else json.optLong("logoFileId", 0L),
                )
            } else {
                ProfessionalProfile()
            }

            val schedule = if (version < 6) appointments.withLegacyDurations() else appointments
            return ClinicSnapshot(
                patients, schedule, patientRecords, visits, radiographs, prescriptions,
                documentPhotos, digitalSignatures, medicalCertificates,
                treatmentPlans, treatmentProcedures, treatmentBudgets, informedConsents,
                documentSignatures, documentHashes, reminders, reminderSettings,
                professional, patientRecordDrafts,
            ).apply { validate() }
        }

        private val minDay = LocalDate.MIN.toEpochDay()
        private val maxDay = LocalDate.MAX.toEpochDay()
        private const val currentVersion = 19

        private fun JSONArray.attachment(version: Int, index: Int): AttachmentContent {
            val value = getString(index)
            if (version < 5) return EmbeddedAttachment(value)
            val size = integer(index + 1)
            if (size !in 1L..maxAttachmentBytes.toLong()) throw IOException("Invalid attachment size")
            return AttachmentRef(value, size.toInt())
        }

        private fun JSONArray.integer(index: Int): Long = when (val value = get(index)) {
            is Int -> value.toLong()
            is Long -> value
            else -> throw IOException("Expected integer")
        }

        private fun <T> JSONArray.rows(parse: (JSONArray) -> T): List<T> =
            List(length()) { index -> parse(getJSONArray(index)) }
    }
}
