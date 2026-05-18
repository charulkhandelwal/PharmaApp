package com.example.pharmaapp.Api

import ResetPasswordRequest
import ResetPasswordResponse
import VerifyForgotOtpRequest
import VerifyForgotOtpResponse
import android.provider.DocumentsContract
import com.example.pharmaapp.model.AddMedicineResponse
import com.example.pharmaapp.model.AddSellListRequest
import com.example.pharmaapp.model.AddSellListResponse
import com.example.pharmaapp.model.DashboardResponse
import com.example.pharmaapp.model.DeleteMedicineResponse
import com.example.pharmaapp.model.DocumentStatusResponse
import com.example.pharmaapp.model.DocumentUploadResponse
import com.example.pharmaapp.model.ForgotPasswordRequest
import com.example.pharmaapp.model.ForgotPasswordResponse
import com.example.pharmaapp.model.LoginRequest
import com.example.pharmaapp.model.LoginResponse
import com.example.pharmaapp.model.MedicineDetailResponse
import com.example.pharmaapp.model.MedicineListResponse
import com.example.pharmaapp.model.OrderDetailResponse
import com.example.pharmaapp.model.OrderListResponse
import com.example.pharmaapp.model.ProfileResponse
import com.example.pharmaapp.model.RegisterRequest
import com.example.pharmaapp.model.RegisterResponse
import com.example.pharmaapp.model.RestrictedMedicineResponse
import com.example.pharmaapp.model.SetPasswordRequest
import com.example.pharmaapp.model.SetPasswordResponse
import com.example.pharmaapp.model.UpdateMedicineRequest
import com.example.pharmaapp.model.UpdateMedicineResponse
import com.example.pharmaapp.model.VerifyOtpRequest
import com.example.pharmaapp.model.VerifyOtpResponse
import com.example.pharmaapp.model.VerifySignUpOtpRequest
import com.example.pharmaapp.model.VerifySignUpOtpResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("pharmacy/login")
    fun sendOtp(
        @Body request: LoginRequest
    ): Call<LoginResponse>

    @POST("pharmacy/verify-login-otp")
    fun verifyOtp(
        @Body request: VerifyOtpRequest
    ): Call<VerifyOtpResponse>

    @GET("pharmacy/dashboard")
    fun getDashboard(): Call<DashboardResponse>

    @GET("pharmacy/me")
    fun getProfile(): Call<ProfileResponse>

    @GET("pharmacy/medicine/booking/list")
    fun getOrdersList(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("keyword") keyword: String?
    ): Call<OrderListResponse>

    @GET("pharmacy/medicine/pharmacy/list")
    fun getMedicinesList(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int
    ): Call<MedicineListResponse>

    @GET("pharmacy/medicine/detail/{id}")
    fun getMedicineDetails(
        @Path("id") medicineId: String
    ): Call<MedicineDetailResponse>

    @GET("pharmacy/medicine/list")
    fun getRestrictedMedicines(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("keyword") keyword: String?,
        @Query("isRestricted") isRestricted: Boolean?,
        @Query("isPrescriptionRequired") isPrescriptionRequired: Boolean?,
        @Query("type") type: String?
    ): Call<RestrictedMedicineResponse>


    @POST("pharmacy/medicine/add-sell-list/{id}")
    fun addToSellList(
        @Path("id") medicineId: String,
        @Body request: AddSellListRequest
    ): Call<AddSellListResponse>

    @Multipart
    @POST("pharmacy/medicine/add")
    fun addMedicine(
        @Part("name") name: RequestBody,
        @Part("brandName") brandName: RequestBody,
        @Part("genericName") genericName: RequestBody,
        @Part("type") type: RequestBody,
        @Part("strength") strength: RequestBody,
        @Part("barcode") barcode: RequestBody,
        @Part("price") price: RequestBody,
        @Part("status") status: RequestBody,
        @Part("isPrescriptionRequired") isPrescriptionRequired: RequestBody,
        @Part image: MultipartBody.Part?
    ): Call<AddMedicineResponse>

    @PUT("pharmacy/medicine/{id}")
    fun updateMedicine(
        @Path("id") id: String,
        @Body request: UpdateMedicineRequest
    ): Call<UpdateMedicineResponse>

    @DELETE("pharmacy/medicine/{id}")
    fun deleteMedicine(
        @Path("id") id: String
    ): Call<DeleteMedicineResponse>

    @Multipart
    @PUT("pharmacy/profile")
    fun updateProfile(
        @Part("name") name: RequestBody,
        @Part("speciality") speciality: RequestBody,
        @Part("address") address: RequestBody, // JSON String format mein jayega
        @Part profilePic: MultipartBody.Part? = null // Optional image
    ): Call<ProfileResponse>


    @GET("pharmacy/medicine/booking/{id}")
    fun getOrderDetails(
        @Path("id") orderId: String
    ): Call<OrderDetailResponse>

    @POST("pharmacy/register")
    fun registerPharmacy(@Body request: RegisterRequest
    ): Call<RegisterResponse>


    @POST("pharmacy/verify-otp")
    fun verifySignUpOtp(@Body request: VerifySignUpOtpRequest): Call<VerifySignUpOtpResponse>

    @POST("pharmacy/set-password")
    fun setPassword(
        @Header("Authorization") tempToken: String,
        @Body request: SetPasswordRequest
    ): Call<SetPasswordResponse>

    @Multipart
    @PUT("pharmacy/document/upload")
    fun uploadDocument(
        @Part parts: List<MultipartBody.Part>
    ): Call<DocumentUploadResponse>
    @GET("pharmacy/document/status")
    fun getDocumentStatus(): Call<DocumentStatusResponse>

    @POST("pharmacy/forgot-password/request")
    fun forgotPasswordRequest(@Body request: ForgotPasswordRequest): Call<ForgotPasswordResponse>
    @POST("pharmacy/forgot-password/verify")
    fun verifyForgotOtp(@Body request: VerifyForgotOtpRequest): Call<VerifyForgotOtpResponse>

    @POST("pharmacy/password/forgot")
    fun resetPassword(
        @Header("Authorization") token: String, // "Bearer <token>" format mein jayega
        @Body request: ResetPasswordRequest
    ): Call<ResetPasswordResponse>

}