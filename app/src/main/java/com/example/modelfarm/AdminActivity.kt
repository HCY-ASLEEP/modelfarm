package com.example.modelfarm

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.modelfarm.network.RetrofitClient
import com.example.modelfarm.network.models.ApiResponse
import com.example.modelfarm.network.models.UserWithRole
import com.example.modelfarm.network.services.AdminApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminActivity : AppCompatActivity() {
    private var usersCall: Call<ApiResponse<List<UserWithRole>>>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        val list = findViewById<RecyclerView>(R.id.recyclerView)
        list.layoutManager = LinearLayoutManager(this)
        val progress = findViewById<ProgressBar>(R.id.progressBar)
        progress.visibility = View.VISIBLE
        usersCall = RetrofitClient.create(this, AdminApiService::class.java).getAllUsers()
        usersCall?.enqueue(object : Callback<ApiResponse<List<UserWithRole>>> {
            override fun onResponse(
                call: Call<ApiResponse<List<UserWithRole>>>,
                response: Response<ApiResponse<List<UserWithRole>>>
            ) {
                if (isFinishing || isDestroyed) return
                progress.visibility = View.GONE
                val body = response.body()
                if (response.isSuccessful && body?.code == 200 && body.data != null) {
                    list.adapter = MemberAdapter(body.data)
                    if (body.data.isEmpty()) showMessage("暂无企业成员")
                } else {
                    showMessage(body?.message ?: "加载企业成员失败")
                }
            }

            override fun onFailure(call: Call<ApiResponse<List<UserWithRole>>>, t: Throwable) {
                if (call.isCanceled || isFinishing || isDestroyed) return
                progress.visibility = View.GONE
                showMessage("加载企业成员失败，请稍后重试")
            }
        })
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        usersCall?.cancel()
        super.onDestroy()
    }

    private class MemberAdapter(private val members: List<UserWithRole>) :
        RecyclerView.Adapter<MemberAdapter.Holder>() {
        class Holder(view: View) : RecyclerView.ViewHolder(view) {
            val name: TextView = view.findViewById(android.R.id.text1)
            val details: TextView = view.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
            Holder(LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2, parent, false))

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val member = members[position]
            holder.name.text = member.user.username
            holder.details.text = "${member.user.phone} · ${member.role}"
        }

        override fun getItemCount(): Int = members.size
    }
}
