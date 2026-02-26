package com.example.travelapp.fragment

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.CompositePageTransformer
import androidx.viewpager2.widget.MarginPageTransformer
import androidx.viewpager2.widget.ViewPager2
import com.example.travelapp.activity.AiItineraryActivity
import com.example.travelapp.adapter.CategoryAdapter
import com.example.travelapp.adapter.PopularAdapter
import com.example.travelapp.adapter.RecommendedAdapter
import com.example.travelapp.adapter.SliderAdapter
import com.example.travelapp.domain.Category
import com.example.travelapp.domain.ItemDomain
import com.example.travelapp.domain.SliderItems
import com.example.travelapp.databinding.FragmentHomeBinding
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val database = FirebaseDatabase.getInstance("https://travel-app-capstone-default-rtdb.firebaseio.com/")
    
    private val sliderHandler = Handler(Looper.getMainLooper())
    private val sliderRunnable = Runnable {
        if (_binding != null && binding.viewPagerSlider.adapter != null && (binding.viewPagerSlider.adapter?.itemCount ?: 0) > 0) {
            val nextItem = binding.viewPagerSlider.currentItem + 1
            binding.viewPagerSlider.setCurrentItem(nextItem, true)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnExploreAi.setOnClickListener {
            startActivity(Intent(requireContext(), AiItineraryActivity::class.java))
        }

        loadAllData()
    }

    private fun loadAllData() {
        if (_binding == null) return
        binding.mainLoadingLayout.root.visibility = View.VISIBLE
        
        lifecycleScope.launch {
            try {
                // Fetch data concurrently using async
                val bannersDeferred = async { fetchBanners() }
                val categoriesDeferred = async { fetchCategories() }
                val recommendedDeferred = async { fetchRecommended() }
                val popularDeferred = async { fetchPopular() }

                // Wait for all data to be fetched
                val banners = bannersDeferred.await()
                val categories = categoriesDeferred.await()
                val recommended = recommendedDeferred.await()
                val popular = popularDeferred.await()

                // Update UI on the main thread
                if (_binding != null) {
                    if (banners.isNotEmpty()) setupBannerSlider(banners)
                    if (categories.isNotEmpty()) setupCategoryRecyclerView(categories)
                    if (recommended.isNotEmpty()) setupRecommendedRecyclerView(recommended)
                    if (popular.isNotEmpty()) setupPopularRecyclerView(popular)
                    
                    binding.mainLoadingLayout.root.visibility = View.GONE
                }
            } catch (e: Exception) {
                Log.e("HomeFragment", "Error loading data", e)
                if (_binding != null) {
                    binding.mainLoadingLayout.root.visibility = View.GONE
                }
            }
        }
    }

    private suspend fun fetchBanners(): ArrayList<SliderItems> = withContext(Dispatchers.IO) {
        val list = ArrayList<SliderItems>()
        try {
            val snapshot = database.getReference("Banner").get().await()
            for (child in snapshot.children) {
                child.getValue(SliderItems::class.java)?.let { list.add(it) }
            }
            Log.d("HomeFragment", "Fetched ${list.size} banners")
        } catch (e: Exception) { 
            Log.e("HomeFragment", "Error fetching banners", e)
        }
        list
    }

    private suspend fun fetchCategories(): ArrayList<Category> = withContext(Dispatchers.IO) {
        val list = ArrayList<Category>()
        try {
            val snapshot = database.getReference("Category").get().await()
            for (child in snapshot.children) {
                child.getValue(Category::class.java)?.let { list.add(it) }
            }
            Log.d("HomeFragment", "Fetched ${list.size} categories")
        } catch (e: Exception) { 
            Log.e("HomeFragment", "Error fetching categories", e)
        }
        list
    }

    private suspend fun fetchRecommended(): ArrayList<ItemDomain> = withContext(Dispatchers.IO) {
        val list = ArrayList<ItemDomain>()
        try {
            val snapshot = database.getReference("Item").get().await()
            for (child in snapshot.children) {
                child.getValue(ItemDomain::class.java)?.let { list.add(it) }
            }
            Log.d("HomeFragment", "Fetched ${list.size} recommended items")
        } catch (e: Exception) { 
            Log.e("HomeFragment", "Error fetching recommended", e)
        }
        list
    }

    private suspend fun fetchPopular(): ArrayList<ItemDomain> = withContext(Dispatchers.IO) {
        val list = ArrayList<ItemDomain>()
        try {
            val snapshot = database.getReference("Popular").get().await()
            for (child in snapshot.children) {
                child.getValue(ItemDomain::class.java)?.let { list.add(it) }
            }
            Log.d("HomeFragment", "Fetched ${list.size} popular items")
        } catch (e: Exception) { 
            Log.e("HomeFragment", "Error fetching popular", e)
        }
        list
    }

    private fun setupBannerSlider(items: ArrayList<SliderItems>) {
        if (items.isEmpty()) return
        val viewPager = binding.viewPagerSlider
        viewPager.adapter = SliderAdapter(items, viewPager)
        viewPager.clipToPadding = false
        viewPager.clipChildren = false
        viewPager.offscreenPageLimit = 3
        viewPager.getChildAt(0)?.overScrollMode = RecyclerView.OVER_SCROLL_NEVER

        val transformer = CompositePageTransformer()
        transformer.addTransformer(MarginPageTransformer(40))
        viewPager.setPageTransformer(transformer)
        
        // Infinite scroll: set starting point in middle
        val startPos = Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2 % items.size)
        viewPager.setCurrentItem(startPos, false)

        // Reset progress bar
        binding.sliderProgressBar.max = items.size * 100
        
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val actualPosition = position % items.size
                binding.sliderProgressBar.progress = (actualPosition + 1) * 100
                
                sliderHandler.removeCallbacks(sliderRunnable)
                sliderHandler.postDelayed(sliderRunnable, 3000)
            }
        })
        
        // Start auto-scroll
        sliderHandler.postDelayed(sliderRunnable, 3000)
    }

    private fun setupCategoryRecyclerView(list: ArrayList<Category>) {
        binding.recyclerViewCategory.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerViewCategory.adapter = CategoryAdapter(list)
    }

    private fun setupRecommendedRecyclerView(list: ArrayList<ItemDomain>) {
        binding.recyclerViewRecommended.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.recyclerViewRecommended.adapter = RecommendedAdapter(list)
    }

    private fun setupPopularRecyclerView(list: ArrayList<ItemDomain>) {
        binding.recyclerViewPopular.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.recyclerViewPopular.adapter = PopularAdapter(list)
    }

    override fun onPause() {
        super.onPause()
        sliderHandler.removeCallbacks(sliderRunnable)
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null && binding.viewPagerSlider.adapter != null && (binding.viewPagerSlider.adapter?.itemCount ?: 0) > 0) {
            sliderHandler.postDelayed(sliderRunnable, 3000)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        sliderHandler.removeCallbacks(sliderRunnable)
        _binding = null
    }
}
